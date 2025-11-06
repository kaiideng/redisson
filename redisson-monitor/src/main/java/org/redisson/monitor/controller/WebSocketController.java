package org.redisson.monitor.controller;

import org.redisson.monitor.model.DeadlockDetectionResult;
import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.TransactionStats;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * 发送锁统计数据到所有订阅者
     */
    public void sendLockStats(List<LockStats> lockStats) {
        messagingTemplate.convertAndSend("/topic/lock-stats", lockStats);
    }

    /**
     * 发送事务统计数据到所有订阅者
     */
    public void sendTransactionStats(List<TransactionStats> transactionStats) {
        messagingTemplate.convertAndSend("/topic/transaction-stats", transactionStats);
    }

    /**
     * 发送死锁检测结果到所有订阅者
     */
    public void sendDeadlockDetectionResult(DeadlockDetectionResult deadlockResult) {
        messagingTemplate.convertAndSend("/topic/deadlock-result", deadlockResult);
    }
}