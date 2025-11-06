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
package org.redisson.api;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 多维度分布式限流引擎接口
 * 支持基于用户/IP/接口的复合限流规则
 * 
 * @author Nikita Koksharov
 */
public interface RMultiDimensionRateLimiter extends RExpirable {
    
    /**
     * 尝试获取权限
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @return true如果获取到权限，false否则
     */
    boolean tryAcquire(Map<String, String> dimensions);
    
    /**
     * 尝试获取权限
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @param permits 需要的权限数量
     * @return true如果获取到权限，false否则
     */
    boolean tryAcquire(Map<String, String> dimensions, long permits);
    
    /**
     * 尝试获取权限
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @param timeout 等待超时时间
     * @param unit 时间单位
     * @return true如果获取到权限，false否则
     */
    boolean tryAcquire(Map<String, String> dimensions, long timeout, TimeUnit unit);
    
    /**
     * 尝试获取权限
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @param permits 需要的权限数量
     * @param timeout 等待超时时间
     * @param unit 时间单位
     * @return true如果获取到权限，false否则
     */
    boolean tryAcquire(Map<String, String> dimensions, long permits, long timeout, TimeUnit unit);
    
    /**
     * 尝试获取权限
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @param timeout 等待超时时间
     * @return true如果获取到权限，false否则
     */
    boolean tryAcquire(Map<String, String> dimensions, Duration timeout);
    
    /**
     * 尝试获取权限
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @param permits 需要的权限数量
     * @param timeout 等待超时时间
     * @return true如果获取到权限，false否则
     */
    boolean tryAcquire(Map<String, String> dimensions, long permits, Duration timeout);
    
    /**
     * 获取权限，阻塞直到获取到
     *
     * @param dimensions 维度参数，包含user、ip、api等
     */
    void acquire(Map<String, String> dimensions);
    
    /**
     * 获取权限，阻塞直到获取到
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @param permits 需要的权限数量
     */
    void acquire(Map<String, String> dimensions, long permits);
    
    /**
     * 设置限流规则
     *
     * @param rule 限流规则
     */
    void setRule(RateLimitRule rule);
    
    /**
     * 尝试设置限流规则
     *
     * @param rule 限流规则
     * @return true如果设置成功，false否则
     */
    boolean trySetRule(RateLimitRule rule);
    
    /**
     * 获取限流规则
     *
     * @return 限流规则
     */
    RateLimitRule getRule();
    
    /**
     * 释放权限
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @param permits 释放的权限数量
     */
    void release(Map<String, String> dimensions, long permits);
    
    /**
     * 获取可用权限数量
     *
     * @param dimensions 维度参数，包含user、ip、api等
     * @return 可用权限数量
     */
    long availablePermits(Map<String, String> dimensions);
    
}
