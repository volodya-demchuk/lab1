package com.example.kitchen.buffer;

import com.example.kitchen.model.Order;

import java.util.LinkedList;
import java.util.Queue;

/**
 * A naive buffer WITHOUT synchronization to demonstrate incorrect behavior.
 * Multiple threads access this buffer concurrently - races and lost updates may occur.
 */
public class OrderBufferNoSync {
    private final Queue<Order> queue;
    private final int capacity;

    public OrderBufferNoSync(int capacity) {
        this.capacity = capacity;
        this.queue = new LinkedList<>();
    }

    public boolean put(Order order) {
        if (queue.size() >= capacity) {
            return false;
        }
        return queue.add(order);
    }

    public Order take() {
        return queue.poll();
    }

    public int size() {
        return queue.size();
    }
}
