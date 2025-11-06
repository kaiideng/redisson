package org.redisson.monitor.model;

import java.time.Instant;

public class LockStats {
    private String lockName;
    private String lockType;
    private boolean isLocked;
    private boolean isHeldByCurrentThread;
    private int holdCount;
    private long threadId;
    private Instant timestamp;

    // Getters and setters
    public String getLockName() {
        return lockName;
    }

    public void setLockName(String lockName) {
        this.lockName = lockName;
    }

    public String getLockType() {
        return lockType;
    }

    public void setLockType(String lockType) {
        this.lockType = lockType;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public boolean isHeldByCurrentThread() {
        return isHeldByCurrentThread;
    }

    public void setHeldByCurrentThread(boolean heldByCurrentThread) {
        isHeldByCurrentThread = heldByCurrentThread;
    }

    public int getHoldCount() {
        return holdCount;
    }

    public void setHoldCount(int holdCount) {
        this.holdCount = holdCount;
    }

    public long getThreadId() {
        return threadId;
    }

    public void setThreadId(long threadId) {
        this.threadId = threadId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}