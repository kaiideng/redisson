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
import java.util.ArrayList;
import java.util.List;

/**
 * 限流规则类
 * 支持基于多维度的限流配置
 * 
 * @author Nikita Koksharov
 */
public class RateLimitRule {
    
    /**
     * 规则名称
     */
    private String name;
    
    /**
     * 限流维度列表
     */
    private List<RateLimitDimension> dimensions = new ArrayList<>();
    
    /**
     * 限流速率
     */
    private long rate;
    
    /**
     * 时间间隔
     */
    private Duration rateInterval;
    
    /**
     * 最大排队长度
     */
    private int maxQueueSize = 100;
    
    /**
     * 超时时间
     */
    private Duration timeout = Duration.ofSeconds(10);
    
    public RateLimitRule() {
    }
    
    public RateLimitRule(String name, List<RateLimitDimension> dimensions, long rate, Duration rateInterval) {
        this.name = name;
        this.dimensions = dimensions;
        this.rate = rate;
        this.rateInterval = rateInterval;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public List<RateLimitDimension> getDimensions() {
        return dimensions;
    }
    
    public void setDimensions(List<RateLimitDimension> dimensions) {
        this.dimensions = dimensions;
    }
    
    public long getRate() {
        return rate;
    }
    
    public void setRate(long rate) {
        this.rate = rate;
    }
    
    public Duration getRateInterval() {
        return rateInterval;
    }
    
    public void setRateInterval(Duration rateInterval) {
        this.rateInterval = rateInterval;
    }
    
    public int getMaxQueueSize() {
        return maxQueueSize;
    }
    
    public void setMaxQueueSize(int maxQueueSize) {
        this.maxQueueSize = maxQueueSize;
    }
    
    public Duration getTimeout() {
        return timeout;
    }
    
    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }
    
    @Override
    public String toString() {
        return "RateLimitRule [name=" + name + ", dimensions=" + dimensions + ", rate=" + rate + ", rateInterval="
                + rateInterval + ", maxQueueSize=" + maxQueueSize + ", timeout=" + timeout + "]";
    }
    
}
