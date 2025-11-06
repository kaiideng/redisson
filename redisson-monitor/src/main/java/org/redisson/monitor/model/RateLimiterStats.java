package org.redisson.monitor.model;

import java.time.Instant;

public class RateLimiterStats {
    private String limiterName;
    private long rate;
    private long rateInterval;
    private int permitsPerSecond;
    private long availablePermits;
    private long acquireTime;
    private Instant timestamp;

    // Getters and setters
    public String getLimiterName() {
        return limiterName;
    }

    public void setLimiterName(String limiterName) {
        this.limiterName = limiterName;
    }

    public long getRate() {
        return rate;
    }

    public void setRate(long rate) {
        this.rate = rate;
    }

    public long getRateInterval() {
        return rateInterval;
    }

    public void setRateInterval(long rateInterval) {
        this.rateInterval = rateInterval;
    }

    public int getPermitsPerSecond() {
        return permitsPerSecond;
    }

    public void setPermitsPerSecond(int permitsPerSecond) {
        this.permitsPerSecond = permitsPerSecond;
    }

    public long getAvailablePermits() {
        return availablePermits;
    }

    public void setAvailablePermits(long availablePermits) {
        this.availablePermits = availablePermits;
    }

    public long getAcquireTime() {
        return acquireTime;
    }

    public void setAcquireTime(long acquireTime) {
        this.acquireTime = acquireTime;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}