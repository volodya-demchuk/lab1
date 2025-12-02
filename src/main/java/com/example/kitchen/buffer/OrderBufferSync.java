package com.example.kitchen.buffer;

import com.example.kitchen.model.Order;

/**
 * A thread-safe bounded buffer implemented using wait/notify and synchronized.
 */
public class OrderBufferSync {
    private final Order[] buffer;
    private int head = 0;
    private int tail = 0;
    private int count = 0;

    public OrderBufferSync(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        this.buffer = new Order[capacity];
    }

    public synchronized void put(Order order) throws InterruptedException {
        while (count == buffer.length) {
            wait();
        }
        buffer[tail] = order;
        tail = (tail + 1) % buffer.length;
        count++;
        notifyAll();
    }

    public synchronized Order take() throws InterruptedException {
        while (count == 0) {
            wait();
        }
        Order order = buffer[head];
        buffer[head] = null;
        head = (head + 1) % buffer.length;
        count--;
        notifyAll();
        return order;
    }

    public synchronized int size() {
        return count;
    }

    public int capacity() {
        return buffer.length;
    }
}
