package com.example.kitchen.workers;

import com.example.kitchen.buffer.OrderBufferNoSync;
import com.example.kitchen.buffer.OrderBufferSync;
import com.example.kitchen.model.Order;

/**
 * Chef produces orders.
 * Two modes: unsynchronized (OrderBufferNoSync) or synchronized (OrderBufferSync).
 */
public class Chef extends Thread {
    private final String dishPrefix;
    private final int ordersToMake;
    private final OrderBufferNoSync noSyncBuffer;
    private final OrderBufferSync syncBuffer;
    private final boolean useSync;
    private final int chefId;
    private final long produceDelayMs;

    public Chef(int chefId, String dishPrefix, int ordersToMake, OrderBufferNoSync buffer, long delayMs) {
        super("Chef-" + chefId);
        this.chefId = chefId;
        this.dishPrefix = dishPrefix;
        this.ordersToMake = ordersToMake;
        this.noSyncBuffer = buffer;
        this.syncBuffer = null;
        this.useSync = false;
        this.produceDelayMs = delayMs;
    }

    public Chef(int chefId, String dishPrefix, int ordersToMake, OrderBufferSync buffer, long delayMs) {
        super("Chef-" + chefId);
        this.chefId = chefId;
        this.dishPrefix = dishPrefix;
        this.ordersToMake = ordersToMake;
        this.noSyncBuffer = null;
        this.syncBuffer = buffer;
        this.useSync = true;
        this.produceDelayMs = delayMs;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < ordersToMake; i++) {
                Order order = new Order(chefId * 1000 + i, dishPrefix + "-" + i);
                if (useSync) {
                    try {
                        syncBuffer.put(order);
                        System.out.println(getName() + " produced (sync): " + order);
                    } catch (InterruptedException e) {
                        System.err.println(getName() + " interrupted while putting (sync).");
                        Thread.currentThread().interrupt();
                        break;
                    }
                } else {
                    boolean ok = noSyncBuffer.put(order);
                    System.out.println(getName() + " produced (no-sync): " + order + " -> " + (ok ? "accepted" : "dropped"));
                }
                try {
                    Thread.sleep(produceDelayMs);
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
