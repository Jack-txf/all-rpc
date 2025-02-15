package com.feng.rpc.core.loadbalancer;

import java.net.InetSocketAddress;

/**
 * @Description: 负载均衡选择器
 * @Author: txf
 * @Date: 2025/2/15
 */
public interface Selector {
    /**
     * 根据服务列表执行一种算法获取一个服务节点
     * @return 具体的服务节点
     */
    InetSocketAddress getNext();
}
