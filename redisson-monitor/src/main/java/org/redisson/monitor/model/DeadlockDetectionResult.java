package org.redisson.monitor.model;

import java.time.Instant;
import java.util.List;

public class DeadlockDetectionResult {
    private boolean hasDeadlock;
    private List<DeadlockChain> deadlockChains;
    private Instant timestamp;

    // Getters and setters
    public boolean isHasDeadlock() {
        return hasDeadlock;
    }

    public void setHasDeadlock(boolean hasDeadlock) {
        this.hasDeadlock = hasDeadlock;
    }

    public List<DeadlockChain> getDeadlockChains() {
        return deadlockChains;
    }

    public void setDeadlockChains(List<DeadlockChain> deadlockChains) {
        this.deadlockChains = deadlockChains;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    // 内部类：死锁链
    public static class DeadlockChain {
        private List<LockHolder> lockHolders;

        public List<LockHolder> getLockHolders() {
            return lockHolders;
        }

        public void setLockHolders(List<LockHolder> lockHolders) {
            this.lockHolders = lockHolders;
        }
    }

    // 内部类：锁持有者
    public static class LockHolder {
        private String lockName;
        private String ownerId;
        private String threadId;
        private String threadName;
        private String transactionId;

        public String getLockName() {
            return lockName;
        }

        public void setLockName(String lockName) {
            this.lockName = lockName;
        }

        public String getOwnerId() {
            return ownerId;
        }

        public void setOwnerId(String ownerId) {
            this.ownerId = ownerId;
        }

        public String getThreadId() {
            return threadId;
        }

        public void setThreadId(String threadId) {
            this.threadId = threadId;
        }

        public String getThreadName() {
            return threadName;
        }

        public void setThreadName(String threadName) {
            this.threadName = threadName;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }
    }
}