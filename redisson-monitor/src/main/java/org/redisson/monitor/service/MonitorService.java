package org.redisson.monitor.service;

import org.redisson.api.RLock;
import org.redisson.api.RTransaction;
import org.redisson.api.RedissonClient;
import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.TransactionStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MonitorService {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private StatsStorageService statsStorageService;

    @Autowired
    private WebSocketController webSocketController;

    /**
     * 定期收集锁统计数据
     */
    @Scheduled(fixedRate = 1000) // 每秒收集一次
    public void collectLockStats() {
        // 获取所有锁名称（这里需要根据实际情况实现，可能需要Redis的key扫描）
        Set<String> lockKeys = redissonClient.getKeys().getKeysByPattern("redisson_lock_*")
                .stream().collect(Collectors.toSet());
        
        List<LockStats> lockStatsList = new ArrayList<>();
        for (String lockKey : lockKeys) {
            try {
                RLock lock = redissonClient.getLock(lockKey);
                LockStats stats = new LockStats();
                stats.setLockName(lockKey);
                stats.setLockType(lock.getClass().getSimpleName());
                stats.setLocked(lock.isLocked());
                stats.setHeldByCurrentThread(lock.isHeldByCurrentThread());
                stats.setHoldCount(lock.getHoldCount());
                stats.setThreadId(Thread.currentThread().getId());
                stats.setThreadName(Thread.currentThread().getName());
                stats.setTimestamp(Instant.now());
                
                lockStatsList.add(stats);
            } catch (Exception e) {
                // 处理异常
                e.printStackTrace();
            }
        }
        
        if (!lockStatsList.isEmpty()) {
            statsStorageService.saveLockStats(lockStatsList);
            webSocketController.sendLockStats(lockStatsList);
        }
    }

    /**
     * 定期收集事务统计数据
     */
    @Scheduled(fixedRate = 1000) // 每秒收集一次
    public void collectTransactionStats() {
        // 获取所有事务相关的key
        Set<String> transactionKeys = redissonClient.getKeys().getKeysByPattern("redisson_transaction_*")
                .stream().collect(Collectors.toSet());
        
        List<TransactionStats> transactionStatsList = new ArrayList<>();
        for (String transactionKey : transactionKeys) {
            try {
                // 这里需要根据实际情况获取事务信息
                TransactionStats stats = new TransactionStats();
                stats.setTransactionId(transactionKey);
                stats.setStatus("ACTIVE");
                stats.setTimestamp(Instant.now());
                
                transactionStatsList.add(stats);
            } catch (Exception e) {
                // 处理异常
                e.printStackTrace();
            }
        }
        
        if (!transactionStatsList.isEmpty()) {
            statsStorageService.saveTransactionStats(transactionStatsList);
            webSocketController.sendTransactionStats(transactionStatsList);
        }
    }

    /**
     * 手动触发收集所有统计数据
     */
    public void triggerCollect() {
        collectLockStats();
        collectTransactionStats();
    }
}