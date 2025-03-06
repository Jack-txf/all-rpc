package com.feng.rpc.core.xml;

import com.feng.rpc.core.compress.CompressFactory;
import com.feng.rpc.core.compress.Compressor;
import com.feng.rpc.core.config.ObjectWrapper;
import com.feng.rpc.core.config.RpcConfiguration;
import com.feng.rpc.core.discovery.RegistryConfig;
import com.feng.rpc.core.loadbalancer.LoadBalancer;
import com.feng.rpc.core.serialize.Serializer;
import com.feng.rpc.core.serialize.SerializerFactory;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * @Description: dom4j解析配置文件
 * @Author: txf
 * @Date: 2025/3/3
 */
@Slf4j
public class Dom4jXmlResolver {
    // resources目录下面的config目录下面的xml文件 ( resource下面最前面没有 / )
    private static final String CONFIG_XML_PATH = "trpc-config/trpc.xml";

    // public static void main(String[] args) {
    //     loadFromXml(new RpcConfiguration());
    // }
    public static void loadFromXml(RpcConfiguration configuration) {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        try (
            InputStream inputStream = loader.getResourceAsStream(CONFIG_XML_PATH)
        ) {
            // 1. 创建 SAXReader 对象
            SAXReader reader = new SAXReader();
            // 2. 加载 XML 文件
            Document document = reader.read(inputStream);
            // 3. 获取根元素 <configuration>
            Element root = document.getRootElement();
            // 一、解析基本信息
            parseBaseInfo(configuration, root);
            // 二、解析注册中心信息
            parseRegistryInfo(configuration, root);

            // 四、解析压缩器信息
            parseCompressInfo(configuration, root);
            // 三、解析序列化器信息
            parseSerializerInfo(configuration, root);

            // 五、解析负载均衡策略信息
            parseLoadBalanceInfo(configuration, root);

            System.out.println(configuration);
        } catch (Exception e) {
            log.info("类路径下找不到该文件：【trpc-config/trpc.xml】, 故不采用配置文件! {}", e.getMessage());
        }
    }

    /**
     * 5.解析负载均衡策略信息
     */
    private static void parseLoadBalanceInfo(RpcConfiguration configuration, Element root) {
        Element loadBalanceElement = root.element("loadBalance");
        if (loadBalanceElement != null) {
            String classStr = loadBalanceElement.attributeValue("class");
            try {
                Class<?> balanceClass = Class.forName(classStr);
                Constructor<?> constructor = balanceClass.getConstructor();
                LoadBalancer balance = (LoadBalancer) constructor.newInstance();
                configuration.setLoadBalancer(balance);
            } catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException |
                     InstantiationException | IllegalAccessException e) {
                log.error("负载均衡 classStr【{}】找不到对应的类.", classStr);
            }
        }
    }

    /**
     * 4.解析压缩器信息
     */
    private static void parseCompressInfo(RpcConfiguration configuration, Element root) {
        Element compressElement = root.element("compressor");
        if (compressElement != null) {
            String code = compressElement.attributeValue("code");
            String name = compressElement.attributeValue("name");
            String classStr = compressElement.attributeValue("class");
            try {
                Class<?> compressClass = Class.forName(classStr);
                Constructor<?> constructor = compressClass.getConstructor();
                Object compressImpl = constructor.newInstance();
                ObjectWrapper<Compressor> compressorObjectWrapper =
                        new ObjectWrapper<>(Byte.parseByte(code), name, (Compressor) compressImpl);
                // 添加到压缩器工厂中
                CompressFactory.addCompressor(compressorObjectWrapper);
                configuration.setCompressType(name);
            } catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException |
                     InstantiationException | IllegalAccessException e) {
                log.error("压缩器 classStr【{}】找不到对应的类.", classStr);
            }
        }
    }

    /**
     * 3.解析序列化器信息
     */
    private static void parseSerializerInfo(RpcConfiguration configuration, Element root) {
        Element serializerElement = root.element("serializer");
        if (serializerElement != null) {
            String code = serializerElement.attributeValue("code");
            String name = serializerElement.attributeValue("name");
            String classStr = serializerElement.attributeValue("class");
            try {
                Class<?> serializerClass = Class.forName(classStr);
                Constructor<?> constructor = serializerClass.getConstructor();
                Object serializerImpl = constructor.newInstance();
                ObjectWrapper<Serializer> serializerObjectWrapper =
                        new ObjectWrapper<>(Byte.parseByte(code), name, (Serializer) serializerImpl);
                // 添加到序列化器工厂中
                SerializerFactory.addSerializer(serializerObjectWrapper);
                configuration.setSerializeType(name);
            } catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException |
                     InstantiationException | IllegalAccessException e) {
                log.error("序列化器 classStr【{}】找不到对应的类.", classStr);
            }
        }
    }

    /**
     * 2.解析注册中心信息
     */
    private static void parseRegistryInfo(RpcConfiguration configuration, Element root) {
        Element registryElement = root.element("registry");
        if (registryElement != null) {
            String protocol = registryElement.elementText("protocol"); // zookeeper
            String hostPort = registryElement.elementText("hostPort"); // 127.0.0.1:2181
            String registryStr = protocol + "://" + hostPort;
            RegistryConfig registryConfig = new RegistryConfig(registryStr);
            // registryConfig.createRegistryConnection(); // 创建注册中心的连接
            configuration.setRegistryConfig(registryConfig);
        }
    }
    /**
     * 1.解析基本信息 port, appName, group
     */
    private static void parseBaseInfo(RpcConfiguration configuration, Element root) {
        // 如果有就设置port
        Element portElement = root.element("port");
        if (portElement != null) configuration.setPort(Integer.parseInt(portElement.getText()));
        // 如果有就设置appName
        Element appNameElement = root.element("appName");
        if (appNameElement != null) configuration.setAppName(appNameElement.getText());
        // 如果有就设置group
        Element groupElement = root.element("group");
        if (groupElement != null) configuration.setGroup(groupElement.getText());
    }
}
/*
 <configuration>
     <port>8090</port>
     <appName>all-trpc-dom4j</appName>
     <group>all-trpc-dom4j-group</group>

     <registry>
         <protocol>zookeeper</protocol>
         <hostPort>127.0.0.1:2181</hostPort>
     </registry>

     <!-- 序列化器 -->
     <serializer code="3" name="hessian" class="com.feng.rpc.core.serialize.impl.HessianSerializer"/>
     <!-- 压缩器 -->
     <compressor code="1" name="gzip" class="com.feng.rpc.core.compress.impl.GzipCompressor"/>
     <!-- 负载均衡策略 -->
     <loadBalance class="com.feng.rpc.core.loadbalancer.impl.RoundRobinLoadBalancer"/>
 </configuration>
 */
