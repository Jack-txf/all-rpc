# all-rpc

## 介绍
基于netty的rpc框架

## 模块说明
【common】 ----  实例接口  <br/>
【proxy】 ----   代理详解相关内容-- 动态代理jdk，cglib  <br/>
【simple-consumer-static】  究极简易rpc--静态代理  <br/>
【simple-provider-static】  究极简易rpc--静态代理  <br/>
【all-tRpc-framework】 --- all-rpc框架源码核心  <br/>
【all-tRpc-demo】 --- all-rpc使用demo  <br/>

浏览顺序

**第一步：**

simple-consumer-static  究极简易rpc--静态代理  <br/>
simple-provider-static  究极简易rpc--静态代理  <br/>
-----------------------------------------------静态代理的问题，想必可以一眼发现。。。



**第二步：**
安装zookeeper3.8.4
将zoo_sample.cfg复制一份 --> zoo.cfg <br/>
然后在里面修改
```conf
dataDir=E:\\dev-env\\apache-zookeeper-3.8.4-bin\\data
# the port at which the clients will connect
clientPort=2181  
clientPortAddress=0.0.0.0  
maxClientCnxns=60  
```

## 1.simple-demo

