package org.redisson.monitor.service;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.monitor.model.DeadlockDetectionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DeadlockDetectionService {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private WebSocketController webSocketController;

    /**
     * 定期执行死锁检测
     */
    @Scheduled(fixedRate = 5000) // 每5秒检测一次
    public void detectDeadlocks() {
        DeadlockDetectionResult result = new DeadlockDetectionResult();
        
        // 获取所有锁
        Set<String> lockKeys = redissonClient.getKeys().getKeysByPattern("redisson_lock_*")
                .stream().collect(Collectors.toSet());
        
        // 构建锁关系图
        Map<String, LockInfo> lockMap = new HashMap<>();
        for (String lockKey : lockKeys) {
            try {
                RLock lock = redissonClient.getLock(lockKey);
                if (lock.isLocked()) {
                    LockInfo lockInfo = new LockInfo();
                    lockInfo.setLockName(lockKey);
                    // 这里需要获取实际的锁持有者信息
                    lockInfo.setOwnerId("unknown");
                    lockMap.put(lockKey, lockInfo);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        // 简单的死锁检测逻辑（实际实现需要更复杂的算法）
        boolean hasDeadlock = false;
        List<DeadlockDetectionResult.DeadlockChain> deadlockChains = new ArrayList<>();
        
        // TODO: 实现实际的死锁检测算法
        
        result.setHasDeadlock(hasDeadlock);
        result.setDeadlockChains(deadlockChains);
        result.setTimestamp(Instant.now());
        
        // 发送死锁检测结果到前端
        webSocketController.sendDeadlockDetectionResult(result);
    }

    /**
     * 手动触发死锁检测
     */
    public DeadlockDetectionResult triggerDeadlockDetection() {
        DeadlockDetectionResult result = new DeadlockDetectionResult();
        // 实现手动检测逻辑
        return result;
    }

    /**
     * 释放死锁中的锁
     */
    public boolean releaseDeadlockLocks(List<String> lockNames) {
        boolean success = true;
        for (String lockName : lockNames) {
            try {
                RLock lock = redissonClient.getLock(lockName);
                lock.forceUnlock();
            } catch (Exception e) {
                e.printStackTrace();
                success = false;
            }
        }
        return success;
    }

    // 内部类：锁信息
    private static class LockInfo {
        private String lockName;
        private String ownerId;
        private List<String> waitingThreads;

        // Getters and setters
        public String getLockName() {
            return lockName;
        }

        public void setLockName(String lockName) {
            this.lockName = lockName;
        }

        public String getOwnerId() {
            return ownerId;
        }

        public void setOwnerId(String ownerId) {
            this.ownerId = ownerId;
        }

        public List<String> getWaitingThreads() {
            return waitingThreads;
        }

        public void setWaitingThreads(List<String> waitingThreads) {
            this.waitingThreads = waitingThreads;
        }
    }
}