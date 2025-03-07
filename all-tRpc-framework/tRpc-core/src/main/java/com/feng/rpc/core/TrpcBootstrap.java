package com.feng.rpc.core;

import com.feng.rpc.common.annotation.TrpcApi;
import com.feng.rpc.core.channelhandler.MethodCallHandler;
import com.feng.rpc.core.channelhandler.TrpcRequestDecoder;
import com.feng.rpc.core.channelhandler.TrpcResponseEncoder;
import com.feng.rpc.core.config.RpcConfiguration;
import com.feng.rpc.core.discovery.Registry;
import com.feng.rpc.core.discovery.RegistryConfig;
import com.feng.rpc.core.loadbalancer.LoadBalancer;
import com.feng.rpc.core.other.HeartbeatDetector;
import com.feng.rpc.core.protocol.TrpcRequest;
import com.feng.rpc.core.service.ReferenceConfig;
import com.feng.rpc.core.service.ServiceConfig;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LoggingHandler;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.InetSocketAddress;
import java.net.URL;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

@Slf4j
public class TrpcBootstrap {
    // 单例，每个应用程序只有一个
    private static TrpcBootstrap trpcBootstrap;
    /// ======================================================
    // 维护已经发布且暴露的服务列表 key-> interface的全限定名  value -> ServiceConfig
    public static final Map<String, ServiceConfig<?>> SERVERS_LIST = new ConcurrentHashMap<>(16);
    public static final ThreadLocal<TrpcRequest> REQUEST_THREAD_LOCAL = new ThreadLocal<>();
    // 连接的缓存,如果使用InetSocketAddress这样的类做key，一定要看他有没有重写equals方法和toString方法
    public final static Map<InetSocketAddress, Channel> CHANNEL_CACHE = new ConcurrentHashMap<>(16);
    // 缓存请求的响应时间，用于排序(最短响应时间)
    public final static TreeMap<Long, Channel> ANSWER_TIME_CHANNEL_CACHE = new TreeMap<>();
    // 定义全局的对外挂起的 completableFuture
    public final static Map<Long, CompletableFuture<Object>> PENDING_REQUEST = new ConcurrentHashMap<>(128);
    ///======================================================
    // 配置
    @Setter
    @Getter
    private RpcConfiguration configuration;
    // 是否配置过扫描包
    private boolean isScan = false;
    // 构造器私有化
    private TrpcBootstrap() {
        this.configuration = new RpcConfiguration();
    }
    // 获取实例
    public static TrpcBootstrap getInstance() {
        if (trpcBootstrap == null) {
            synchronized (TrpcBootstrap.class) {
                if (trpcBootstrap == null) {
                    trpcBootstrap = new TrpcBootstrap();
                }
            }
        }
        return trpcBootstrap;
    }

    /**
     *  1. 设置应用名称
     */
    public TrpcBootstrap appName( String appName ) {
        configuration.setAppName(appName);
        return this;
    }
    ///  设置组名
    public TrpcBootstrap group(String group) {
        this.getConfiguration().setGroup(group);
        return this;
    }

    /**
     * 设置netty绑定的端口号
     * @param port netty绑定的端口号
     * @return TrpcBootstrap
     */
    public TrpcBootstrap nettyPort(int port) {
        configuration.setPort(port);
        return this;
    }

    /**
     *  2. 设置注册中心是哪个
     */
    public TrpcBootstrap registry( RegistryConfig registryConfig ) {
        // 传递过来的参数registryConfig，还没有创建连接，在这里创建与注册中心的连接
        // registryConfig.createRegistryConnection(); // 创建注册中心的连接
        configuration.setRegistryConfig(registryConfig); // 设置服务注册中心
        return this;
    }

    /**
     * 3. 配置负载均衡策略
     */
    public TrpcBootstrap loadBalancer(LoadBalancer loadBalancer) {
        //configuration.setLoadBalancer(loadBalancer);
        return this;
    }

    /**
     * 4. 设置序列化方式
     * @param serializeType 序列化方式
     * @return TrpcBootstrap
     */
    public TrpcBootstrap serializeType(String serializeType) {
        configuration.setSerializeType(serializeType);
        if (log.isInfoEnabled()) {
            log.info("配置了使用的序列化的方式为【{}】.", serializeType);
        }
        return this;
    }

    /**
     * 5. 设置压缩方式
     * @param compressType 压缩方式
     * @return TrpcBootstrap
     */
    public TrpcBootstrap compress(String compressType) {
        configuration.setCompressType(compressType);
        if (log.isInfoEnabled()) {
            log.info("配置了使用的压缩方式为【{}】.", compressType);
        }
        return this;
    }

    /// ============================================================================================服务提供方
    /**
     * 4. 设置扫描包---- 提供者
     * @param packageName 包名
     */
    public TrpcBootstrap scan(String packageName) {
        isScan = true;
        // 0.获得与注册中心的连接
        configuration.getRegistryConfig().createRegistryConnection();
        // 1. 获取指定包 path 下的所有类的全限定名
        List<String> classNames = getAllClassName(packageName);
        // 2.1 拿到所有标注了TrpcApi注解的类
        List<? extends Class<?>> classes = getTrpcClassesByList(classNames);
        //  2.2遍历这些构建实例
        for (Class<?> clazz : classes) {
            Class<?>[] interfaces = clazz.getInterfaces(); // 获取到他的接口
            Object instance;
            try {
                instance = clazz.getConstructor().newInstance(); // 通过无参构造器创建一个实例
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
            // 获取注解的group
            TrpcApi annotation = clazz.getAnnotation(TrpcApi.class);
            String group = annotation.group();
            // 3.将这些接口发布
            for (Class<?> anInterface : interfaces) {
                ServiceConfig<?> serviceConfig = new ServiceConfig<>();
                serviceConfig.setInterface(anInterface);
                serviceConfig.setRef(instance);
                serviceConfig.setGroup(group);
                if (log.isDebugEnabled()){
                    log.debug("---->已经通过包扫描，将服务【{}】发布.",anInterface);
                }
                // 3、发布
                publish(serviceConfig);
            }
        }
        return this;
    }
    private TrpcBootstrap publish( ServiceConfig<?> service ) {
        configuration.getRegistryConfig().getRegistry().register(service);
        // 维护一个映射关系
        SERVERS_LIST.put(service.getInterface().getName(), service);
        return this;
    }

    // 根据得到的所有全限定名，拿到标注了TrpcApi注解的class
    private  List<? extends Class<?>> getTrpcClassesByList( List<String> classNames ) {
        return classNames.stream()
                .map(className -> {
                    try {
                        return Class.forName(className); // 加载类
                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                }).filter(clazz -> clazz.isAnnotationPresent(TrpcApi.class))// 获取到所有有TrpcApi注解的类
                .collect(Collectors.toList()); // 拿到所有标注了TrpcApi注解的类
    }

    // 获取指定包 packageName 下的所有类的全限定名
    private List<String> getAllClassName(String packageName) {
        // 1、通过packageName获得绝对路径
        // com.feng.xxx.yyy -> E://aaa/bbb/sss/com/feng/xxx/yyy
        String basePath = packageName.replaceAll("\\.","/");
        URL url = Thread.currentThread().getContextClassLoader().getResource(basePath);
        if(url == null)  throw new RuntimeException("包扫描时，发现路径不存在. 或者是一个空目录"); // 如果是一个空目录，或者没有这个目录,抛一个异常
        //log.info("【协议：绝对路径】: {}", url);
        // 2.判断处理
        List<String> classNames = new ArrayList<>();
        String protocol = url.getProtocol();
        if ("file".equals(protocol)) { // 指定的包名如果是文件目录
            File directory = new File(url.getFile());
            if (directory.exists() && directory.isDirectory()) { // 如果是目录并且该目录存在
                classNames.addAll(getClassNamesFromDirectory(packageName, directory));
            }
        } else if ("jar".equals(protocol)) { // 指定的包名如果是jar包
            String jarPath = url.getPath().substring(5, url.getPath().indexOf("!"));
            JarFile jarFile = null;
            try {
                jarFile = new JarFile(jarPath);
                classNames.addAll(Objects.requireNonNull(getClassNamesFromJar(packageName, jarFile)));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            throw new RuntimeException("文件协议不支持.");
        }
        for (String className : classNames) {
            log.info("【扫描到的类class】: {}", className);
        }
        return classNames;
    }
    private List<String> getClassNamesFromDirectory(String packageName, File directory) {
        // directory绝对路径: F:\jcode2\all-rpc\all-tRpc-demo\demo-simple-provider\target\classes\com\feng\demo
        List<String> classNames = new ArrayList<>();
        for (File file : Objects.requireNonNull(directory.listFiles())) {
            if (file.isDirectory()) { // 如果是目录，那么就递归处理
                classNames.addAll(getClassNamesFromDirectory(packageName + "." + file.getName(), file));
            } else if (file.getName().endsWith(".class")) { // 如果是java类文件
                String className = packageName + "." + file.getName().substring(0, file.getName().length() - 6);
                classNames.add(className);
            }
        }
        return classNames;
    }
    private List<String> getClassNamesFromJar(String packageName, JarFile jarFile) {
        System.out.println(jarFile);
        System.out.println(packageName);
        return null;
    }

    /**
     * end. 服务启动, 启动netty服务
     */
    public void start() {
        if (!isScan) { // 如果没有扫描过
            // TODO 默认扫描启动类所在的包 看有没有@EnableTrpc注解标识的主启动类
            // scan("com.feng.demo");
            log.error("请配置需要扫描的包！===> TrpcBootstrap.getInstance().scan(\"xxxx\").start()");
            // 关闭与注册中心的连接
            configuration.getRegistryConfig().getRegistry().close();
            return ;
        }

        // 1、创建eventLoop，老板只负责处理请求，之后会将请求分发至worker
        EventLoopGroup boss = new NioEventLoopGroup(2);
        EventLoopGroup worker = new NioEventLoopGroup(10);
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            // 3.配置服务
            bootstrap = bootstrap.group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel socketChannel) throws Exception {
                            // 是核心，我们需要添加很多入站和出站的handler
                            socketChannel.pipeline().addLast(new LoggingHandler()) // 打印日志
                                .addLast(new TrpcRequestDecoder())  // 请求过来，需要解码
                                // 根据请求进行方法调用
                                .addLast(new MethodCallHandler())
                                .addLast(new TrpcResponseEncoder()) // 响应回去，需要编码
                            ;
                        }
                    });
            // 4.绑定端口
            log.info(" port: {}", configuration.getPort());
            ChannelFuture channelFuture = bootstrap.bind(configuration.getPort());
            // 添加监听器，异步处理绑定结果
            channelFuture.addListener((ChannelFutureListener) future -> {
                if (future.isSuccess()) {
                    log.info("【服务端启动成功】: 端口：{}", configuration.getPort());
                } else {
                    log.error("服务器启动失败", future.cause());
                    boss.shutdownGracefully();
                    worker.shutdownGracefully();
                }
            });
            // 5.关闭
            channelFuture.channel().closeFuture().addListener((ChannelFutureListener) future -> {
                log.info("服务器关闭");
                boss.shutdownGracefully();
                worker.shutdownGracefully();
            });
        } catch (Exception e) {
            log.error("服务器启动失败", e);
            boss.shutdownGracefully();
            worker.shutdownGracefully();
        }
    }
    /// ======================================================================================================  消费方
    public TrpcBootstrap reference(ReferenceConfig<?> reference) {
        // 开启对这个服务的心跳检测
        //HeartbeatDetector.detectHeartbeat(reference.getInterface().getName());
        // 在这个方法里我们是否可以拿到相关的配置项-注册中心
        // reference传进来把我们的一些信息设置进去----------
        // 1、reference需要一个注册中心, 分组信息
        reference.setRegistry(configuration.getRegistryConfig().getRegistry());
        reference.setGroup(getConfiguration().getGroup());
        return this;
    }

}
