package com.feng.rpc.common.test;

import com.feng.rpc.common.utils.zookeeper.ZookeeperNode;
import com.feng.rpc.common.utils.zookeeper.ZookeeperUtil;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.ZooKeeper;
import org.junit.Test;

public class TestAll {
    @Test
    public void testCreateZookeeper() {
        ZooKeeper zk = ZookeeperUtil.createZookeeper(); // 得到一个zk实例
        ZookeeperUtil.createNode(zk, new ZookeeperNode("/test1", "test".getBytes()), null, CreateMode.PERSISTENT);

        for (String child : ZookeeperUtil.getChildren(zk, "/zookeeper", null)) {
            System.out.println(child);
        }

        ZookeeperUtil.close(zk);
    }
}
