package org.redisson.monitor.controller;

import org.redisson.monitor.model.DeadlockDetectionResult;
import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.TransactionStats;
import org.redisson.monitor.service.DeadlockDetectionService;
import org.redisson.monitor.service.MonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
public class StatsController {

    @Autowired
    private MonitorService monitorService;

    @Autowired
    private DeadlockDetectionService deadlockDetectionService;

    /**
     * 手动触发数据收集
     */
    @PostMapping("/api/collect")
    public String triggerCollect() {
        monitorService.triggerCollect();
        return "Data collection triggered successfully";
    }

    /**
     * 手动触发死锁检测
     */
    @PostMapping("/api/detect-deadlocks")
    public DeadlockDetectionResult triggerDeadlockDetection() {
        return deadlockDetectionService.triggerDeadlockDetection();
    }

    /**
     * 释放死锁中的锁
     */
    @PostMapping("/api/release-deadlock")
    public boolean releaseDeadlockLocks(@RequestBody List<String> lockNames) {
        return deadlockDetectionService.releaseDeadlockLocks(lockNames);
    }

    /**
     * 查询锁历史统计数据
     */
    @GetMapping("/api/lock-stats")
    public List<LockStats> getLockStats(
            @RequestParam(required = false) String lockName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        // 实现查询逻辑
        return null;
    }

    /**
     * 查询事务历史统计数据
     */
    @GetMapping("/api/transaction-stats")
    public List<TransactionStats> getTransactionStats(
            @RequestParam(required = false) String transactionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        // 实现查询逻辑
        return null;
    }
}
