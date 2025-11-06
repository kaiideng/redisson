package org.redisson.monitor.controller;

import org.influxdb.InfluxDB;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;
import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.RateLimiterStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
public class StatsController {

    @Autowired
    private InfluxDB influxDB;

    /**
     * 查询锁历史统计数据
     */
    @GetMapping("/api/lock-stats")
    public List<LockStats> getLockStats(
            @RequestParam(required = false) String lockName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {

        String query = buildLockStatsQuery(lockName, start, end);
        return executeLockStatsQuery(query);
    }

    /**
     * 查询限流器历史统计数据
     */
    @GetMapping("/api/limiter-stats")
    public List<RateLimiterStats> getRateLimiterStats(
            @RequestParam(required = false) String limiterName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {

        String query = buildRateLimiterStatsQuery(limiterName, start, end);
        return executeRateLimiterStatsQuery(query);
    }

    private String buildLockStatsQuery(String lockName, Instant start, Instant end) {
        StringBuilder query = new StringBuilder("from(bucket: \"redisson-monitor\")
                |> range(start: ");
        query.append(start.toString());
        query.append(", stop: ");
        query.append(end.toString());
        query.append(")
                |> filter(fn: (r) => r._measurement == \"LockStats\")");

        if (lockName != null && !lockName.isEmpty()) {
            query.append("\n                |> filter(fn: (r) => r.lockName == \"");
            query.append(lockName);
            query.append("\"");
        }

        query.append("\n                |> sort(columns: [\"_time\"])");
        return query.toString();
    }

    private List<LockStats> executeLockStatsQuery(String query) {
        QueryApi queryApi = influxDBClient.getQueryApi();
        List<FluxTable> tables = queryApi.query(query);

        List<LockStats> result = new ArrayList<>();
        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                LockStats stats = new LockStats();
                stats.setLockName(record.getValueByKey("lockName").toString());
                stats.setLockType(record.getValueByKey("lockType").toString());
                stats.setLocked(Boolean.parseBoolean(record.getValueByKey("isLocked").toString()));
                stats.setHeldByCurrentThread(Boolean.parseBoolean(record.getValueByKey("isHeldByCurrentThread").toString()));
                stats.setHoldCount(Integer.parseInt(record.getValueByKey("holdCount").toString()));
                stats.setThreadId(Long.parseLong(record.getValueByKey("threadId").toString()));
                stats.setTimestamp(record.getTime());
                result.add(stats);
            }
        }
        return result;
    }

    private String buildRateLimiterStatsQuery(String limiterName, Instant start, Instant end) {
        StringBuilder query = new StringBuilder("from(bucket: \"redisson-monitor\")
                |> range(start: ");
        query.append(start.toString());
        query.append(", stop: ");
        query.append(end.toString());
        query.append(")
                |> filter(fn: (r) => r._measurement == \"RateLimiterStats\")");

        if (limiterName != null && !limiterName.isEmpty()) {
            query.append("\n                |> filter(fn: (r) => r.limiterName == \"");
            query.append(limiterName);
            query.append("\"");
        }

        query.append("\n                |> sort(columns: [\"_time\"])");
        return query.toString();
    }

    private List<RateLimiterStats> executeRateLimiterStatsQuery(String query) {
        QueryApi queryApi = influxDBClient.getQueryApi();
        List<FluxTable> tables = queryApi.query(query);

        List<RateLimiterStats> result = new ArrayList<>();
        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                RateLimiterStats stats = new RateLimiterStats();
                stats.setLimiterName(record.getValueByKey("limiterName").toString());
                stats.setRate(Long.parseLong(record.getValueByKey("rate").toString()));
                stats.setRateInterval(Long.parseLong(record.getValueByKey("rateInterval").toString()));
                stats.setAvailablePermits(Long.parseLong(record.getValueByKey("availablePermits").toString()));
                stats.setAcquireTime(Long.parseLong(record.getValueByKey("acquireTime").toString()));
                stats.setTimestamp(record.getTime());
                result.add(stats);
            }
        }
        return result;
    }
}
