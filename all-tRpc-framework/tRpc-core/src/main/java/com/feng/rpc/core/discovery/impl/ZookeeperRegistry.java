package com.feng.rpc.core.discovery.impl;

import com.feng.rpc.common.Constant;
import com.feng.rpc.common.exception.DiscoveryException;
import com.feng.rpc.common.utils.NetUtils;
import com.feng.rpc.common.utils.zookeeper.ZookeeperNode;
import com.feng.rpc.common.utils.zookeeper.ZookeeperUtil;
import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.awareness.DynamicUpAndDown;
import com.feng.rpc.core.discovery.AbstractRegistry;
import com.feng.rpc.core.service.ServiceConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.ZooKeeper;

import java.net.InetSocketAddress;
import java.util.List;


@Slf4j
public class ZookeeperRegistry extends AbstractRegistry {
    // 维护一个zk实例
    private final ZooKeeper zooKeeper;
    
    public ZookeeperRegistry() {
        this.zooKeeper = ZookeeperUtil.createZookeeper();
    }
    
    public ZookeeperRegistry(String connectString,int timeout) {
        this.zooKeeper = ZookeeperUtil.createZookeeper(connectString,timeout);
    }
    
    @Override
    public void register(ServiceConfig<?> service) {
        // 服务名称的节点 ----  "/tprc-metadata/providers/接口全限定名"
        String parentNode = Constant.BASE_PROVIDERS_PATH +"/"+service.getInterface().getName();
        // 建立服务节点这个节点应该是一个持久节点
        if(!ZookeeperUtil.exists(zooKeeper,parentNode,null)){
            ZookeeperNode zookeeperNode = new ZookeeperNode(parentNode,null);
            ZookeeperUtil.createNode(zooKeeper, zookeeperNode, null, CreateMode.PERSISTENT);
        }
        // 建立分组节点
        parentNode = parentNode + "/" + service.getGroup();
        if(!ZookeeperUtil.exists(zooKeeper,parentNode,null)){
            ZookeeperNode zookeeperNode = new ZookeeperNode(parentNode,null);
            ZookeeperUtil.createNode(zooKeeper, zookeeperNode, null, CreateMode.PERSISTENT);
        }
        // 创建本机的临时节点, ip:port ,
        // 服务提供方的端口一般自己设定，我们还需要一个获取ip的方法
        // ip我们通常是需要一个局域网ip，不是127.0.0.1,也不是ipv6
        // 192.168.12.121
        String node = parentNode + "/" + NetUtils.getIp() + ":" + TrpcBootstrap.getInstance().getConfiguration().getPort();
        if(!ZookeeperUtil.exists(zooKeeper,node,null)){
            ZookeeperNode zookeeperNode = new ZookeeperNode(node,null);
            ZookeeperUtil.createNode(zooKeeper, zookeeperNode, null, CreateMode.EPHEMERAL);
        }
        log.info("服务{}，注册ok",service.getInterface().getName());
    }
    
    /**
     * 拉取合适的服务列表
     * @param serviceName 服务名称
     * @return 服务列表
     */
    @Override
    public List<InetSocketAddress> lookup(String serviceName,String group) {
        // 1、找到服务对应的节点
        String serviceNode = Constant.BASE_PROVIDERS_PATH + "/" + serviceName + "/" +group;
        // List<String> children = ZookeeperUtil.getChildren(zooKeeper, serviceNode, null);

        // 2、从zk中获取他的子节点, 192.168.12.123:2151 ----------- 动态感知上下线
        List<String> children = ZookeeperUtil.getChildren(zooKeeper, serviceNode, new DynamicUpAndDown());
        // 获取了所有的可用的服务列表
        List<InetSocketAddress> inetSocketAddresses = children.stream().map(ipString -> {
           String[] ipAndPort = ipString.split(":");
           String ip = ipAndPort[0];
           int port = Integer.parseInt(ipAndPort[1]);
           return new InetSocketAddress(ip, port);
        }).toList();

        if(inetSocketAddresses.isEmpty()){
           throw new DiscoveryException("未发现任何可用的服务主机.");
        }
        return inetSocketAddresses;
    }

    @Override
    public void close() {
        try {
            this.zooKeeper.close();
        } catch (InterruptedException e) {
            log.error("关闭zookeeper时发生问题：",e);
        }
    }
}
