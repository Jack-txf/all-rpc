package com.feng.rpc.core.loadbalancer.impl;

import com.feng.rpc.common.exception.LoadBalancerException;
import com.feng.rpc.core.loadbalancer.AbstractLoadBalancer;
import com.feng.rpc.core.loadbalancer.Selector;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 轮询的负载均衡策略
 * @author txf
 * @createTime 2025/2/15
 */
@Slf4j
public class RoundRobinLoadBalancer extends AbstractLoadBalancer {
    
    @Override
    protected Selector getSelector(List<InetSocketAddress> serviceList) {
        return new RoundRobinSelector(serviceList);
    }
    
    private static class RoundRobinSelector implements Selector{
        private final List<InetSocketAddress> serviceList;
        private final AtomicInteger index;
    
        public RoundRobinSelector(List<InetSocketAddress> serviceList) {
            this.serviceList = serviceList;
            this.index = new AtomicInteger(0);
        }
    
        @Override
        public InetSocketAddress getNext() {
            if(serviceList == null || serviceList.isEmpty()){
                log.error("进行负载均衡选取节点时发现服务列表为空.");
                throw new LoadBalancerException();
            }
            
            InetSocketAddress address = serviceList.get(index.get());
            // 如果他到了最后的一个位置，重置
            if(index.get() == serviceList.size() - 1){
                index.set(0);
            } else {
                // 游标后移一位
                index.incrementAndGet();
            }
            return address;
        }
    }
    
}
