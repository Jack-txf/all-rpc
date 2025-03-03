package com.feng.rpc.core.spi;

import com.feng.rpc.common.exception.SpiException;
import com.feng.rpc.core.config.ObjectWrapper;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/3 14:20
 * @注释 spi机制-发现相关配置
 */
@Slf4j
public class SpiHandler {
    // 定义一个basePath
    private static final String BASE_PATH = "META-INF/trpc-services";
    // 先定义一个缓存，保存spi相关的原始内容
    // 这个里面保存的是
    /**
     * META-INF/trpc-services目录下面的所有文件
     * key是文件名 [接口的全限定名]
     * value是该文件里面包含所对应的实现类名称 [实现类的全限定名] --- value的格式（一行一个） [code-type-impl]
     */
    private static final Map<String, List<String>> SPI_CONTENT = new ConcurrentHashMap<>(8);
    // 缓存的是每一个接口所对应的实现的实例
    private static final Map<Class<?>,List<ObjectWrapper<?>>> SPI_IMPLEMENT = new ConcurrentHashMap<>(32);
    // 加载当前类之后需要将spi信息进行保存，避免运行时频繁执行IO
    static {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        URL fileUrl = classLoader.getResource(BASE_PATH);
        if(fileUrl != null) {
            File file = new File(fileUrl.getPath());
            File[] children = file.listFiles();
            if(children != null) {
                for (File child : children) {
                    String key = child.getName();
                    List<String> value = getImplNames(child);
                    SPI_CONTENT.put(key, value);
                }
            }
        }
    }

    /**
     * 获取文件所有的实现名称
     * @param child 文件对象
     * @return      实现类的权限定名称结合
     */
    private static List<String> getImplNames(File child) { // 1. 该类加载到内存的时候，就运行扫描文件
        try(
                FileReader fileReader = new FileReader(child);
                BufferedReader bufferedReader = new BufferedReader(fileReader)
        )
        {
            List<String> implNames = new ArrayList<>();
            while (true){
                String line = bufferedReader.readLine();
                if (line == null || line.isEmpty()) break;
                implNames.add(line);
            }
            return implNames;
        } catch (IOException e){
            log.error("读取spi文件时发生异常.",e);
        }
        return null;
    }

    /**
     * 获取所有和当前服务相关的实例
     * @param clazz 一个服务接口的class实例
     * @return       实现类的实例集合
     * @param <T>
     */
    public synchronized static <T> List<ObjectWrapper<T>> getList(Class<T> clazz) {
        // 1、优先走缓存
        List<ObjectWrapper<?>> objectWrappers = SPI_IMPLEMENT.get(clazz);
        if(objectWrappers != null && !objectWrappers.isEmpty()){
            return objectWrappers.stream().map( wrapper -> (ObjectWrapper<T>)wrapper )
                    .collect(Collectors.toList());
        }
        // 2、构建缓存
        buildCache(clazz);
        // 3、再次获取
        objectWrappers = SPI_IMPLEMENT.get(clazz);
        if(objectWrappers != null && !objectWrappers.isEmpty()){
            return objectWrappers.stream().map( wrapper -> (ObjectWrapper<T>)wrapper )
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
    /**
     * 构建clazz相关的缓存
     * @param clazz 一个类的class实例
     */
    private static void buildCache(Class<?> clazz) {
        // 1、通过clazz获取与之匹配的实现名称
        String name = clazz.getName();
        List<String> implNames = SPI_CONTENT.get(name);
        if(implNames == null || implNames.isEmpty()) return;

        // 2、实例化所有的实现
        List<ObjectWrapper<?>> impls = new ArrayList<>();
        for (String implName : implNames) {
            try {
                // 首先进行分割
                String[] codeAndTypeAndName = implName.split("-");
                if(codeAndTypeAndName.length != 3){
                    throw new SpiException("您配置的spi文件不合法");
                }
                Byte code = Byte.valueOf(codeAndTypeAndName[0]);
                String type = codeAndTypeAndName[1];
                String implementName = codeAndTypeAndName[2];

                Class<?> aClass = Class.forName(implementName);
                Object impl = aClass.getConstructor().newInstance();
                ObjectWrapper<?> objectWrapper = new ObjectWrapper<>(code,type,impl);
                impls.add(objectWrapper);
            } catch (ClassNotFoundException | NoSuchMethodException | InstantiationException | IllegalAccessException |
                     InvocationTargetException e){
                log.error("实例化【{}】的实现时发生了异常",implName,e);
            }
        }
        SPI_IMPLEMENT.put(clazz,impls);
    }
}
