package org.bbva.com.transform;

import java.util.concurrent.atomic.AtomicInteger;

public class ValidationTransform {
    private final AtomicInteger counter = new AtomicInteger(1);
    public void validateThreadPoolSizeAndMaxThreadPool(int threadPoolSize,int maxThreadPoolSize){
        if (threadPoolSize == 0) throw new IllegalArgumentException("threadPoolSize must not be 0");
        if (maxThreadPoolSize == 0) throw new IllegalArgumentException("maxThreadPoolSize must not be 0");
    }
    public boolean resetIfMaxReached(int maxCounter) {
        if (maxCounter <= 0) throw new IllegalArgumentException("maxCounter must be greater than 0");
        return this.counter.compareAndSet(maxCounter,1);
    }
}
