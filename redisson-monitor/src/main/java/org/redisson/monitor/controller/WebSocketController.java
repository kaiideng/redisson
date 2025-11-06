package org.redisson.monitor.controller;

import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.RateLimiterStats;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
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
     * 发送限流器统计数据到所有订阅者
     */
    public void sendRateLimiterStats(List<RateLimiterStats> limiterStats) {
        messagingTemplate.convertAndSend("/topic/limiter-stats", limiterStats);
    }

    /**
     * 处理客户端连接请求
     */
    @MessageMapping("/connect")
    @SendTo("/topic/connection")
    public String connect(String message) {
        return "Connected to Redisson Monitor: " + message;
    }
}
