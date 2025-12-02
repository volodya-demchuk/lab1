package com.example.kitchen.workers;

import com.example.kitchen.buffer.OrderBufferNoSync;
import com.example.kitchen.buffer.OrderBufferSync;
import com.example.kitchen.model.Order;

/**
 * Waiter consumes orders.
 * Two modes: unsynchronized (OrderBufferNoSync) or synchronized (OrderBufferSync).
 */
public class Waiter extends Thread {
    private final OrderBufferNoSync noSyncBuffer;
    private final OrderBufferSync syncBuffer;
    private final boolean useSync;
    private final int maxTakeAttempts;
    private final long serveDelayMs;

    public Waiter(String name, OrderBufferNoSync buffer, int maxTakeAttempts, long delayMs) {
        super(name);
        this.noSyncBuffer = buffer;
        this.syncBuffer = null;
        this.useSync = false;
        this.maxTakeAttempts = maxTakeAttempts;
        this.serveDelayMs = delayMs;
    }

    public Waiter(String name, OrderBufferSync buffer, int maxTakeAttempts, long delayMs) {
        super(name);
        this.noSyncBuffer = null;
        this.syncBuffer = buffer;
        this.useSync = true;
        this.maxTakeAttempts = maxTakeAttempts;
        this.serveDelayMs = delayMs;
    }

    @Override
    public void run() {
        try {
            int attempts = 0;
            while (attempts < maxTakeAttempts && !Thread.currentThread().isInterrupted()) {
                if (useSync) {
                    try {
                        Order order = syncBuffer.take();
                        System.out.println(getName() + " served (sync): " + order);
                    } catch (InterruptedException e) {
                        System.err.println(getName() + " interrupted while taking (sync).");
                        Thread.currentThread().interrupt();
                        break;
                    }
                } else {
                    Order order = noSyncBuffer.take();
                    if (order != null) {
                        System.out.println(getName() + " served (no-sync): " + order);
                    } else {
                        System.out.println(getName() + " found nothing to serve (no-sync).");
                    }
                }
                attempts++;
                try {
                    Thread.sleep(serveDelayMs);
                } catch (InterruptedException e) {
                    System.err.println(getName() + " interrupted during sleep.");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        } catch (RuntimeException e) {
            System.err.println(getName() + " encountered runtime exception: " + e.getMessage());
        }
    }
}
