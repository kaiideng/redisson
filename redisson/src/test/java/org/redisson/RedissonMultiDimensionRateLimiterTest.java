/**
 * Copyright (c) 2013-2024 Nikita Koksharov
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.redisson;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RMultiDimensionRateLimiter;
import org.redisson.api.RateLimitDimension;
import org.redisson.api.RateLimitRule;
import org.redisson.config.Config;

public class RedissonMultiDimensionRateLimiterTest {

    private RedissonClient redisson;

    @BeforeEach
    public void setUp() {
        Config config = new Config();
        config.useSingleServer().setAddress("redis://127.0.0.1:6379");
        redisson = Redisson.create(config);
    }

    @AfterEach
    public void tearDown() {
        redisson.shutdown();
    }

    @Test
    public void testTryAcquire() throws InterruptedException {
        RMultiDimensionRateLimiter rateLimiter = redisson.getMultiDimensionRateLimiter("test-multi-rate-limiter");
        
        // 设置限流规则：每秒10个请求
        RateLimitRule rule = new RateLimitRule();
        rule.setName("test-rule");
        rule.setRate(10);
        rule.setRateInterval(Duration.ofSeconds(1));
        rateLimiter.setRule(rule);
        
        // 准备维度参数
        Map<String, String> dimensions = new HashMap<>();
        dimensions.put("user", "testuser");
        dimensions.put("ip", "127.0.0.1");
        dimensions.put("api", "/test");
        
        // 测试获取权限
        boolean result = rateLimiter.tryAcquire(dimensions);
        assertThat(result).isTrue();
        
        // 测试获取多个权限
        result = rateLimiter.tryAcquire(dimensions, 5);
        assertThat(result).isTrue();
        
        // 测试获取超过限流的权限
        result = rateLimiter.tryAcquire(dimensions, 10);
        assertThat(result).isFalse();
        
        // 等待一秒后再试
        Thread.sleep(1000);
        result = rateLimiter.tryAcquire(dimensions, 10);
        assertThat(result).isTrue();
    }

    @Test
    public void testAcquire() throws InterruptedException {
        RMultiDimensionRateLimiter rateLimiter = redisson.getMultiDimensionRateLimiter("test-multi-rate-limiter-2");
        
        // 设置限流规则：每秒2个请求
        RateLimitRule rule = new RateLimitRule();
        rule.setName("test-rule-2");
        rule.setRate(2);
        rule.setRateInterval(Duration.ofSeconds(1));
        rateLimiter.setRule(rule);
        
        // 准备维度参数
        Map<String, String> dimensions = new HashMap<>();
        dimensions.put("user", "testuser");
        dimensions.put("api", "/test");
        
        // 测试阻塞获取权限
        long startTime = System.currentTimeMillis();
        rateLimiter.acquire(dimensions);
        rateLimiter.acquire(dimensions);
        rateLimiter.acquire(dimensions); // 这会阻塞大约1秒
        long endTime = System.currentTimeMillis();
        
        assertThat(endTime - startTime).isGreaterThanOrEqualTo(1000);
    }

    @Test
    public void testRelease() throws InterruptedException {
        RMultiDimensionRateLimiter rateLimiter = redisson.getMultiDimensionRateLimiter("test-multi-rate-limiter-3");
        
        // 设置限流规则：每秒5个请求
        RateLimitRule rule = new RateLimitRule();
        rule.setName("test-rule-3");
        rule.setRate(5);
        rule.setRateInterval(Duration.ofSeconds(1));
        rateLimiter.setRule(rule);
        
        // 准备维度参数
        Map<String, String> dimensions = new HashMap<>();
        dimensions.put("ip", "127.0.0.1");
        
        // 获取所有权限
        for (int i = 0; i < 5; i++) {
            assertThat(rateLimiter.tryAcquire(dimensions)).isTrue();
        }
        
        // 测试无法获取更多权限
        assertThat(rateLimiter.tryAcquire(dimensions)).isFalse();
        
        // 释放一些权限
        rateLimiter.release(dimensions, 2);
        
        // 测试可以获取释放的权限
        assertThat(rateLimiter.tryAcquire(dimensions, 2)).isTrue();
    }

    @Test
    public void testAvailablePermits() throws InterruptedException {
        RMultiDimensionRateLimiter rateLimiter = redisson.getMultiDimensionRateLimiter("test-multi-rate-limiter-4");
        
        // 设置限流规则：每秒3个请求
        RateLimitRule rule = new RateLimitRule();
        rule.setName("test-rule-4");
        rule.setRate(3);
        rule.setRateInterval(Duration.ofSeconds(1));
        rateLimiter.setRule(rule);
        
        // 准备维度参数
        Map<String, String> dimensions = new HashMap<>();
        dimensions.put("user", "testuser");
        dimensions.put("ip", "127.0.0.1");
        
        // 测试可用权限
        assertThat(rateLimiter.availablePermits(dimensions)).isEqualTo(3);
        
        // 获取一个权限
        rateLimiter.tryAcquire(dimensions);
        assertThat(rateLimiter.availablePermits(dimensions)).isEqualTo(2);
        
        // 等待一秒后测试可用权限
        Thread.sleep(1000);
        assertThat(rateLimiter.availablePermits(dimensions)).isEqualTo(3);
    }

    @Test
    public void testTrySetRule() {
        RMultiDimensionRateLimiter rateLimiter = redisson.getMultiDimensionRateLimiter("test-multi-rate-limiter-5");
        
        // 设置第一个规则
        RateLimitRule rule1 = new RateLimitRule();
        rule1.setName("test-rule-5-1");
        rule1.setRate(10);
        rule1.setRateInterval(Duration.ofSeconds(1));
        boolean result = rateLimiter.trySetRule(rule1);
        assertThat(result).isTrue();
        
        // 尝试设置第二个规则，应该失败
        RateLimitRule rule2 = new RateLimitRule();
        rule2.setName("test-rule-5-2");
        rule2.setRate(20);
        rule2.setRateInterval(Duration.ofSeconds(1));
        result = rateLimiter.trySetRule(rule2);
        assertThat(result).isFalse();
        
        // 使用setRule覆盖规则
        rateLimiter.setRule(rule2);
        RateLimitRule currentRule = rateLimiter.getRule();
        assertThat(currentRule.getName()).isEqualTo("test-rule-5-2");
        assertThat(currentRule.getRate()).isEqualTo(20);
    }

}
