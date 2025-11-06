package org.redisson.monitor.service;

import org.influxdb.InfluxDB;
import org.influxdb.dto.Point;
import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.RateLimiterStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class StatsStorageService {

    @Autowired
    private InfluxDB influxDB;

    /**
     * 保存锁统计数据到InfluxDB
     */
    public void saveLockStats(List<LockStats> lockStatsList) {
        try {
            for (LockStats stats : lockStatsList) {
                Point point = Point.measurement("lock_stats")
                        .time(System.currentTimeMillis(), TimeUnit.MILLISECONDS)
                        .tag("lock_name", stats.getLockName())
                        .tag("lock_type", stats.getLockType())
                        .addField("is_locked", stats.isLocked())
                        .addField("is_held_by_current_thread", stats.isHeldByCurrentThread())
                        .addField("lock_count", stats.getLockCount())
                        .addField("wait_time", stats.getWaitTime())
                        .build();
                influxDB.write("redisson-monitor", "autogen", point);
            }
        } catch (Exception e) {
            // 处理异常
            e.printStackTrace();
        }
    }

    /**
     * 保存限流器统计数据到InfluxDB
     */
    public void saveRateLimiterStats(List<RateLimiterStats> limiterStatsList) {
        try {
            for (RateLimiterStats stats : limiterStatsList) {
                Point point = Point.measurement("rate_limiter_stats")
                        .time(System.currentTimeMillis(), TimeUnit.MILLISECONDS)
                        .tag("limiter_name", stats.getLimiterName())
                        .addField("rate", stats.getRate())
                        .addField("available_permits", stats.getAvailablePermits())
                        .addField("acquired_permits", stats.getAcquiredPermits())
                        .addField("waiting_threads", stats.getWaitingThreads())
                        .build();
                influxDB.write("redisson-monitor", "autogen", point);
            }
        } catch (Exception e) {
            // 处理异常
            e.printStackTrace();
        }
    }
}
