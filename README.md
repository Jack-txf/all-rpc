# all-rpc

基于 Netty 的自定义 RPC 框架，支持服务注册发现、负载均衡、序列化、压缩、限流等特性，并提供 Spring Boot Starter 集成。

## 技术栈

- **通信框架**：Netty 4.1.89.Final
- **注册中心**：Zookeeper 3.8.1 / Nacos
- **序列化**：JDK、JSON（Fastjson2）、Hessian
- **压缩**：Gzip
- **负载均衡**：轮询、一致性哈希、最短响应时间
- **限流**：令牌桶算法
- **JDK 版本**：17
- **构建工具**：Maven

## 模块说明

| 模块 | 说明 |
|------|------|
| `common` | 示例接口（`UserService`、`User`） |
| `proxy` | 代理详解：JDK 动态代理、CGLIB 动态代理 |
| `simple-consumer-static` | 极简 RPC — 静态代理（消费者端） |
| `simple-provider-static` | 极简 RPC — 静态代理（提供者端） |
| `all-tRpc-framework` | RPC 框架核心源码 |
| `all-tRpc-demo` | RPC 框架使用示例 |
| `all-trpc-spring-boot-starter` | Spring Boot 自动装配 Starter |

### 框架核心模块（`all-tRpc-framework`）

| 子模块 | 说明 |
|--------|------|
| `tRpc-common` | 公共注解（`@TrpcApi`）和常量 |
| `tRpc-core` | 核心实现：网络通信、注册中心、负载均衡、序列化、压缩、心跳检测、限流 |

### Demo 模块（`all-tRpc-demo`）

| 子模块 | 说明 |
|--------|------|
| `demo-api` | 服务接口定义 |
| `demo-simple-provider` | 简单提供者示例 |
| `demo-simple-consumer` | 简单消费者示例 |
| `demo-springboot-provider` | Spring Boot 集成提供者示例 |

## 快速开始

### 环境准备

1. 安装 Zookeeper 3.8.4
2. 复制 `zoo_sample.cfg` 为 `zoo.cfg`
3. 修改 `zoo.cfg` 中的 `dataDir` 为本地路径：

```conf
dataDir=E:\dev-env\apache-zookeeper-3.8.4-bin\data
clientPort=2181
clientPortAddress=0.0.0.0
maxClientCnxns=60
```

### 启动流程

**第一步：启动 Zookeeper**

```bash
zkServer.cmd
```

**第二步：启动服务提供者**

运行 `all-tRpc-demo/demo-simple-provider` 下的 `ProviderApplication`

```java
TrpcBootstrap.getInstance()
        .scan("com.feng.demo")
        .start();
```

**第三步：启动服务消费者**

运行 `all-tRpc-demo/demo-simple-consumer` 下的 `ConsumerApplication`

```java
ReferenceConfig<UserService> reference = new ReferenceConfig<>();
reference.setReference(UserService.class);

TrpcBootstrap.getInstance()
        .appName("user-consumer")
        .registry(new RegistryConfig("zookeeper://127.0.0.1:2181"))
        .serializeType("jdk")
        .compress("gzip")
        .reference(reference);

UserService userService = reference.get();
List<User> users = userService.getUserByName("test");
```

### Spring Boot 集成

在启动类上添加 `@EnableTrpc` 注解：

```java
@EnableTrpc
@SpringBootApplication
public class BootApplication {
    public static void main(String[] args) {
        SpringApplication.run(BootApplication.class, args);
    }
}
```

配置 `application.yml`：

```yaml
trpc:
  app-name: demo-provider
  port: 9000
```

## 框架特性

- **服务注册与发现**：基于 Zookeeper / Nacos
- **多种负载均衡策略**：轮询、一致性哈希、最短响应时间
- **多种序列化方式**：JDK、JSON、Hessian
- **数据压缩**：支持 Gzip 压缩
- **心跳检测**：自动检测服务可用性
- **服务限流**：基于令牌桶算法的限流保护
- **动态上下线**：服务节点动态感知

## 学习路径

**第一步：研究极简 RPC（静态代理）**

- `simple-consumer-static` — 静态代理消费者
- `simple-provider-static` — 静态代理提供者

> 静态代理的问题：代码耦合、无法动态扩展。

**第二步：研究代理机制**

- `proxy` 模块 — JDK 动态代理、CGLIB 动态代理
- 结合文章：[代理详解](https://www.cnblogs.com/jackjavacpp/p/18582124)

**第三步：研究完整框架**

- `all-tRpc-framework` — RPC 框架核心源码
- 结合文章：[RPC 导读](https://www.cnblogs.com/jackjavacpp/p/18729326)

## 相关文章

- [代理详解 — JDK / CGLIB 动态代理](https://www.cnblogs.com/jackjavacpp/p/18582124)
- [RPC 框架导读](https://www.cnblogs.com/jackjavacpp/p/18729326)
