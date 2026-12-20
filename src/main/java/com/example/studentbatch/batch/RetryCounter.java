package com.example.studentbatch.batch;

import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.stereotype.Component;

@Component
public class RetryCounter implements RetryListener {

    private static final Logger log = LoggerFactory.getLogger(RetryCounter.class);

    private final AtomicInteger count = new AtomicInteger();

    @Override
    public <T, E extends Throwable> void onError(RetryContext context, RetryCallback<T, E> callback, Throwable throwable) {
        if (!(throwable instanceof TransientDataAccessException)) {
            return;
        }
        int attempt = count.incrementAndGet();
        log.warn("Тимчасова помилка, повторна спроба №{}: {}", attempt, throwable.getMessage());
    }

    public int get() {
        return count.get();
    }

    public void reset() {
        count.set(0);
    }
}