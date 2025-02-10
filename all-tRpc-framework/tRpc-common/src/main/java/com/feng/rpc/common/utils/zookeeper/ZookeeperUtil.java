package com.feng.rpc.common.utils.zookeeper;

import com.feng.rpc.common.Constant;
import com.feng.rpc.common.exception.ZookeeperException;
import lombok.extern.slf4j.Slf4j;
import org.apache.zookeeper.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/*
 Zookeeeper工具类
 */
@Slf4j
public class ZookeeperUtil {

    // 使用默认配置创建一个Zookeeper实例
    public static ZooKeeper createZookeeper() {
        return createZookeeper(Constant.ZK_CONNECT_PATH, Constant.ZK_TIME_OUT);
    }

    public static ZooKeeper createZookeeper(String connectPath, int timeout) {
        CountDownLatch countDownLatch = new CountDownLatch(1);
        try {
            // 创建zookeeper实例，建立连接
            final ZooKeeper zooKeeper = new ZooKeeper(connectPath, timeout, event -> {
                // 只有连接成功才放行
                if (event.getState() == Watcher.Event.KeeperState.SyncConnected) {
                    log.info("【ZooKeeper客户端已经连接成功。】");
                    countDownLatch.countDown();
                }
            });
            countDownLatch.await();
            // 连接成功就创建根节点，检查是否存在rpc根节点  /tprc-metadata/providers  &&  /tprc-metadata/consumers
            createRoot(zooKeeper);
            return zooKeeper;
        } catch (IOException | InterruptedException e) {
            log.info("创建zookeeper实例时发生异常：",e);
            throw new ZookeeperException("创建zookeeper实例时发生异常");
        }
    }

    private static void createRoot( ZooKeeper zooKeeper) {
        try {
            if (zooKeeper.exists("/tprc-metadata", false) == null) {
                createNode(zooKeeper, new ZookeeperNode("/tprc-metadata", null), event -> {
                    log.info("创建根节点【/tprc-metadata】成功");
                }, CreateMode.PERSISTENT);
            }
            if (zooKeeper.exists(Constant.BASE_PROVIDERS_PATH, false) == null) {
                createNode(zooKeeper, new ZookeeperNode(Constant.BASE_PROVIDERS_PATH, null), event -> {
                    log.info("创建提供者节点【{}】成功",Constant.BASE_PROVIDERS_PATH);
                }, CreateMode.PERSISTENT);
            }
            if (zooKeeper.exists(Constant.BASE_CONSUMERS_PATH, false) == null) {
                createNode(zooKeeper, new ZookeeperNode(Constant.BASE_CONSUMERS_PATH, null), event -> {
                    log.info("创建消费者节点【{}】成功",Constant.BASE_CONSUMERS_PATH);
                }, CreateMode.PERSISTENT);
            }
        } catch (KeeperException | InterruptedException e) {
            log.error( "创建trpc-zookeeper根节点时发生异常：",e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 创建一个节点的工具方法
     * @param zooKeeper zooKeeper实例
     * @param node 节点
     * @param watcher watcher实例
     * @param createMode 节点的类型
     * @return true: 成功创建  false: 已经存在  异常：抛出
     */
    public static Boolean createNode(ZooKeeper zooKeeper, ZookeeperNode node, Watcher watcher, CreateMode createMode){
        try {
            if (zooKeeper.exists(node.getNodePath(), watcher) == null) {
                String result = zooKeeper.create(node.getNodePath(), node.getData(),
                        ZooDefs.Ids.OPEN_ACL_UNSAFE, createMode);
                log.info("节点【{}】，成功创建。",result);
                return true;
            } else {
                log.info("节点【{}】已经存在，无需创建。",node.getNodePath());
                return false;
            }
        } catch (KeeperException | InterruptedException e) {
            log.error("创建基础目录时发生异常：",e);
            throw new ZookeeperException("创建基础目录时发生异常");
        }
    }

    /**
     * 判断节点是否存在
     * @param zk zk实例
     * @param node  节点路劲
     * @param watcher watcher
     * @return ture 存在 | false 不存在
     */
    public static boolean exists(ZooKeeper zk,String node,Watcher watcher){
        try {
            return zk.exists(node,watcher) != null;
        } catch (KeeperException | InterruptedException e) {
            log.error("判断节点[{}]是否存在是发生异常",node,e);
            throw new ZookeeperException(e);
        }
    }

    /**
     * 关闭zookeeper的方法
     * @param zooKeeper zooKeeper实例
     */
    public static void close(ZooKeeper zooKeeper){
        try {
            zooKeeper.close();
        } catch (InterruptedException e) {
            log.error("关闭zookeeper时发生问题：",e);
            throw new ZookeeperException();
        }
    }

    /**
     * 查询一个节点的子元素
     * @param zooKeeper zk实例
     * @param serviceNode 服务节点
     * @return 子元素列表
     */
    public static List<String> getChildren(ZooKeeper zooKeeper, String serviceNode, Watcher watcher) {
        try {
            return zooKeeper.getChildren(serviceNode, watcher);
        } catch (KeeperException | InterruptedException e) {
            log.error("获取节点【{}】的子元素时发生异常.",serviceNode,e);
            throw new ZookeeperException(e);
        }
    }
}
