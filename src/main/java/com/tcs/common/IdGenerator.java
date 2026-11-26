package com.tcs.common;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private final AtomicLong sequence;

    public IdGenerator(long initialValue) {
        this.sequence = new AtomicLong(initialValue);
    }

    public long nextId() {
        return sequence.incrementAndGet();
    }
}
