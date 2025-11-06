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

import org.redisson.api.*;
import org.redisson.client.codec.LongCodec;
import org.redisson.client.codec.StringCodec;
import org.redisson.command.CommandAsyncExecutor;
import org.redisson.misc.CompletableFutureWrapper;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.core.JsonProcessingException;

/**
 * 多维度分布式限流引擎实现
 * 支持基于用户/IP/接口的复合限流规则
 * 结合Redis Stream实现流量峰值削峰与请求排队
 * 
 * @author Nikita Koksharov
 */
public class RedissonMultiDimensionRateLimiter extends RedissonExpirable implements RMultiDimensionRateLimiter {

    RedissonMultiDimensionRateLimiter(CommandAsyncExecutor commandExecutor, String name) {
        super(commandExecutor, name);
    }

    private String getRuleKey() {
        return suffixName(getRawName(), "rule");
    }

    private String getStreamKey(Map<String, String> dimensions) {
        StringBuilder key = new StringBuilder(getRawName());
        key.append(":stream:");
        List<String> sortedKeys = new ArrayList<>(dimensions.keySet());
        Collections.sort(sortedKeys);
        for (String k : sortedKeys) {
            key.append(k).append(":").append(dimensions.get(k)).append(":");
        }
        return key.toString();
    }

    private String getPermitsKey(Map<String, String> dimensions) {
        StringBuilder key = new StringBuilder(getRawName());
        key.append(":permits:");
        List<String> sortedKeys = new ArrayList<>(dimensions.keySet());
        Collections.sort(sortedKeys);
        for (String k : sortedKeys) {
            key.append(k).append(":").append(dimensions.get(k)).append(":");
        }
        return key.toString();
    }

    @Override
    public boolean tryAcquire(Map<String, String> dimensions) {
        return tryAcquire(dimensions, 1);
    }

    @Override
    public boolean tryAcquire(Map<String, String> dimensions, long permits) {
        return get(tryAcquireAsync(dimensions, permits));
    }

    @Override
    public boolean tryAcquire(Map<String, String> dimensions, long timeout, TimeUnit unit) {
        return tryAcquire(dimensions, 1, timeout, unit);
    }

    @Override
    public boolean tryAcquire(Map<String, String> dimensions, long permits, long timeout, TimeUnit unit) {
        return tryAcquire(dimensions, permits, Duration.ofMillis(unit.toMillis(timeout)));
    }

    @Override
    public boolean tryAcquire(Map<String, String> dimensions, Duration timeout) {
        return tryAcquire(dimensions, 1, timeout);
    }

    @Override
    public boolean tryAcquire(Map<String, String> dimensions, long permits, Duration timeout) {
        return get(tryAcquireAsync(dimensions, permits, timeout));
    }

    @Override
    public void acquire(Map<String, String> dimensions) {
        acquire(dimensions, 1);
    }

    @Override
    public void acquire(Map<String, String> dimensions, long permits) {
        get(acquireAsync(dimensions, permits));
    }

    private RFuture<Void> acquireAsync(Map<String, String> dimensions, long permits) {
        CompletionStage<Void> f = tryAcquireAsync(dimensions, permits, Duration.ofMillis(-1)).thenApply(res -> null);
        return new CompletableFutureWrapper<>(f);
    }

    private CompletableFuture<Boolean> tryAcquireAsync(Map<String, String> dimensions, long permits, Duration timeout) {
        long timeoutInMillis = timeout.toMillis();
        long s = System.currentTimeMillis();
        
        return tryAcquireAsyncInner(dimensions, permits).thenCompose(delay -> {
            if (delay == null) {
                return CompletableFuture.completedFuture(true);
            }
            
            if (timeoutInMillis == -1) {
                CompletableFuture<Boolean> f = new CompletableFuture<>();
                getServiceManager().newTimeout(t -> {
                    CompletableFuture<Boolean> r = tryAcquireAsync(dimensions, permits, timeout);
                    commandExecutor.transfer(r, f);
                }, delay, TimeUnit.MILLISECONDS);
                return f;
            }
            
            long el = System.currentTimeMillis() - s;
            long remains = timeoutInMillis - el;
            if (remains <= 0) {
                return CompletableFuture.completedFuture(false);
            }

            CompletableFuture<Boolean> f = new CompletableFuture<>();
            if (remains < delay) {
                getServiceManager().newTimeout(t -> {
                    f.complete(false);
                }, remains, TimeUnit.MILLISECONDS);
            } else {
                long start = System.currentTimeMillis();
                getServiceManager().newTimeout(t -> {
                    long elapsed = System.currentTimeMillis() - start;
                    if (remains <= elapsed) {
                        f.complete(false);
                        return;
                    }

                    CompletableFuture<Boolean> r = tryAcquireAsync(dimensions, permits, Duration.ofMillis(remains - elapsed));
                    commandExecutor.transfer(r, f);
                }, delay, TimeUnit.MILLISECONDS);
            }
            return f;
        }).toCompletableFuture();
    }

    private RFuture<Long> tryAcquireAsyncInner(Map<String, String> dimensions, long permits) {
        byte[] random = getServiceManager().generateIdArray();
        String streamKey = getStreamKey(dimensions);
        String permitsKey = getPermitsKey(dimensions);
        
        return commandExecutor.evalWriteAsync(getRawName(), LongCodec.INSTANCE, RedisCommands.EVAL_LONG,
                "local rule = redis.call('get', KEYS[1]);
                if not rule then
                    return redis.error_reply('RateLimiter is not initialized')
                end
                
                local cjson = require('cjson');
                local ruleObj = cjson.decode(rule);
                local rate = tonumber(ruleObj.rate);
                local interval = tonumber(ruleObj.rateInterval);
                local maxQueueSize = tonumber(ruleObj.maxQueueSize) or 100;
                
                assert(rate >= tonumber(ARGV[1]), 'Requested permits amount cannot exceed defined rate');
                
                local currentTime = tonumber(ARGV[2]);
                local expiredTime = currentTime - interval;
                
                -- 清理过期的请求
                redis.call('zremrangebyscore', KEYS[3], 0, expiredTime);
                
                -- 计算当前可用权限
                local currentPermits = redis.call('zcard', KEYS[3]);
                local availablePermits = rate - currentPermits;
                
                if availablePermits >= tonumber(ARGV[1]) then
                    -- 有足够的权限，直接获取
                    redis.call('zadd', KEYS[3], currentTime, struct.pack('Bc0I', string.len(ARGV[3]), ARGV[3], ARGV[1]));
                    return nil;
                else
                    -- 没有足够的权限，尝试加入队列
                    local queueLength = redis.call('xlen', KEYS[2]);
                    if queueLength >= maxQueueSize then
                        -- 队列已满，拒绝请求
                        return -1;
                    end
                    
                    -- 加入Redis Stream队列
                    local messageId = redis.call('xadd', KEYS[2], '*', 'permits', ARGV[1], 'random', ARGV[3], 'timestamp', currentTime);
                    
                    -- 返回需要等待的时间
                    if currentPermits <= 0 then
                        -- 没有可用权限，需要等待直到第一个请求完成
                        local firstEntry = redis.call('zrange', KEYS[3], 0, 0, 'withscores');
                        if #firstEntry > 0 then
                            return interval - (currentTime - tonumber(firstEntry[2]));
                        end
                    end
                    return interval - (currentTime % interval);
                end",
                Arrays.asList(getRuleKey(), streamKey, permitsKey),
                permits, System.currentTimeMillis(), random);
    }

    @Override
    public void setRule(RateLimitRule rule) {
        get(setRuleAsync(rule));
    }

    @Override
    public boolean trySetRule(RateLimitRule rule) {
        return get(trySetRuleAsync(rule));
    }

    @Override
    public RateLimitRule getRule() {
        return get(getRuleAsync());
    }

    @Override
    public void release(Map<String, String> dimensions, long permits) {
        get(releaseAsync(dimensions, permits));
    }

    @Override
    public long availablePermits(Map<String, String> dimensions) {
        return get(availablePermitsAsync(dimensions));
    }

    private RFuture<Boolean> trySetRuleAsync(RateLimitRule rule) {
        return commandExecutor.evalWriteNoRetryAsync(getRuleKey(), StringCodec.INSTANCE, RedisCommands.EVAL_BOOLEAN,
                "local exists = redis.call('exists', KEYS[1]);
                if exists == 1 then
                    return 0;
                end
                redis.call('set', KEYS[1], ARGV[1]);
                return 1;",
                Collections.singletonList(getRuleKey()),
                toJson(rule));
    }

    private RFuture<Void> setRuleAsync(RateLimitRule rule) {
        return commandExecutor.evalWriteAsync(getRuleKey(), StringCodec.INSTANCE, RedisCommands.EVAL_VOID,
                "redis.call('set', KEYS[1], ARGV[1]);
                return nil;",
                Collections.singletonList(getRuleKey()),
                toJson(rule));
    }

    private RFuture<RateLimitRule> getRuleAsync() {
        return commandExecutor.readAsync(getRuleKey(), StringCodec.INSTANCE, RedisCommands.GET, getRuleKey())
                .thenApply(json -> fromJson(json, RateLimitRule.class));
    }

    private RFuture<Void> releaseAsync(Map<String, String> dimensions, long permits) {
        if (permits < 0) {
            throw new IllegalArgumentException("Permits amount can't be negative");
        }
        if (permits == 0) {
            return new CompletableFutureWrapper<>((Void) null);
        }
        
        String permitsKey = getPermitsKey(dimensions);
        String streamKey = getStreamKey(dimensions);
        
        return commandExecutor.evalWriteAsync(getRawName(), StringCodec.INSTANCE, RedisCommands.EVAL_VOID,
                "local rule = redis.call('get', KEYS[1]);
                if not rule then
                    return redis.error_reply('RateLimiter is not initialized')
                end
                
                local cjson = require('cjson');
                local ruleObj = cjson.decode(rule);
                local rate = tonumber(ruleObj.rate);
                
                -- 释放权限
                local currentPermits = redis.call('zcard', KEYS[3]);
                local newPermits = currentPermits - tonumber(ARGV[1]);
                if newPermits < 0 then
                    newPermits = 0;
                end
                
                -- 从队列中取出等待的请求
                local pendingRequests = redis.call('xrange', KEYS[2], '-', '+', 'COUNT', 10);
                for _, request in ipairs(pendingRequests) do
                    local messageId = request[1];
                    local fields = request[2];
                    local reqPermits = tonumber(fields[2]);
                    local random = fields[4];
                    local timestamp = tonumber(fields[6]);
                    
                    if newPermits + reqPermits <= rate then
                        -- 分配权限给等待的请求
                        redis.call('zadd', KEYS[3], timestamp, struct.pack('Bc0I', string.len(random), random, reqPermits));
                        newPermits = newPermits + reqPermits;
                        -- 从队列中移除该请求
                        redis.call('xdel', KEYS[2], messageId);
                    else
                        break;
                    end
                end
                
                return nil;",
                Arrays.asList(getRuleKey(), streamKey, permitsKey),
                permits);
    }

    private RFuture<Long> availablePermitsAsync(Map<String, String> dimensions) {
        String permitsKey = getPermitsKey(dimensions);
        
        return commandExecutor.evalWriteAsync(getRawName(), LongCodec.INSTANCE, RedisCommands.EVAL_LONG,
                "local rule = redis.call('get', KEYS[1]);
                if not rule then
                    return redis.error_reply('RateLimiter is not initialized')
                end
                
                local cjson = require('cjson');
                local ruleObj = cjson.decode(rule);
                local rate = tonumber(ruleObj.rate);
                local interval = tonumber(ruleObj.rateInterval);
                
                local currentTime = tonumber(ARGV[1]);
                local expiredTime = currentTime - interval;
                
                -- 清理过期的请求
                redis.call('zremrangebyscore', KEYS[2], 0, expiredTime);
                
                -- 计算当前可用权限
                local currentPermits = redis.call('zcard', KEYS[2]);
                return rate - currentPermits;",
                Arrays.asList(getRuleKey(), permitsKey),
                System.currentTimeMillis());
    }
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    static {
        objectMapper.registerModule(new JavaTimeModule());
    }
    
    private String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new org.redisson.client.RedisException("Failed to serialize object to JSON", e);
        }
    }
    
    private <T> T fromJson(String json, Class<T> clazz) {
        if (json == null) {
            return null;
        }
        
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new org.redisson.client.RedisException("Failed to deserialize JSON to object", e);
        }
    }

}
