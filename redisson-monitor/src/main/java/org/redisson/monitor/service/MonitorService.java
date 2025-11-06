package org.redisson.monitor.service;

import org.redisson.api.RLock;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RedissonClient;
import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.RateLimiterStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class MonitorService {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private StatsStorageService statsStorageService;

    /**
     * 定期收集锁统计数据
     */
    @Scheduled(fixedRate = 1000) // 每秒收集一次
    public void collectLockStats() {
        // 获取所有锁名称（这里需要根据实际情况实现，可能需要Redis的key扫描）
        Set<String> lockKeys = redissonClient.getKeys().getKeysByPattern("redisson_lock_*");
        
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
                stats.setTimestamp(Instant.now());
                
                lockStatsList.add(stats);
            } catch (Exception e) {
                // 处理异常
                e.printStackTrace();
            }
        }
        
        if (!lockStatsList.isEmpty()) {
            statsStorageService.saveLockStats(lockStatsList);
        }
    }

    /**
     * 定期收集限流器统计数据
     */
    @Scheduled(fixedRate = 1000) // 每秒收集一次
    public void collectRateLimiterStats() {
        // 获取所有限流器名称
        Set<String> limiterKeys = redissonClient.getKeys().getKeysByPattern("redisson_rate_limiter_*");
        
        List<RateLimiterStats> limiterStatsList = new ArrayList<>();
        for (String limiterKey : limiterKeys) {
            try {
                RRateLimiter limiter = redissonClient.getRateLimiter(limiterKey);
                RateLimiterStats stats = new RateLimiterStats();
                stats.setLimiterName(limiterKey);
                // 这里需要根据实际情况获取限流器参数
                // stats.setRate(limiter.getRate());
                // stats.setRateInterval(limiter.getRateInterval());
                stats.setTimestamp(Instant.now());
                
                limiterStatsList.add(stats);
            } catch (Exception e) {
                // 处理异常
                e.printStackTrace();
            }
        }
        
        if (!limiterStatsList.isEmpty()) {
            statsStorageService.saveRateLimiterStats(limiterStatsList);
        }
    }

    /**
     * 手动触发收集所有统计数据
     */
    public void triggerCollect() {
        collectLockStats();
        collectRateLimiterStats();
    }
}