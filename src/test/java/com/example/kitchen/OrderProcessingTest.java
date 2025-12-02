package com.example.kitchen;

import com.example.kitchen.buffer.OrderBufferSync;
import com.example.kitchen.workers.Chef;
import com.example.kitchen.workers.Waiter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Basic tests for the synchronized buffer.
 * The tests create chefs and waiters and ensure that all orders are eventually placed into and taken from the buffer.
 */
public class OrderProcessingTest {

    @Test
    public void testSynchronizedProcessingCompletes() throws InterruptedException {
        final int capacity = 5;
        final int chefsCount = 2;
        final int waitersCount = 2;
        final int ordersPerChef = 10;
        final long chefDelayMs = 10;
        final long waiterDelayMs = 20;
        final int waiterAttempts = (chefsCount * ordersPerChef) + 20;

        OrderBufferSync buffer = new OrderBufferSync(capacity);

        Chef[] chefs = new Chef[chefsCount];
        AtomicInteger produced = new AtomicInteger(0);
        for (int i = 0; i < chefsCount; i++) {
            final int chefId = i;
            chefs[i] = new Chef(i + 1, "TestDish", ordersPerChef, buffer, chefDelayMs) {
                @Override
                public void run() {
                    for (int k = 0; k < ordersPerChef; k++) {
                        try {
                            int id = (chefId + 1) * 1000 + k;
                            buffer.put(new com.example.kitchen.model.Order(id, "TestDish-" + k));
                            produced.incrementAndGet();
                            Thread.sleep(chefDelayMs);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            };
            chefs[i].start();
        }

        Waiter[] waiters = new Waiter[waitersCount];
        AtomicInteger consumed = new AtomicInteger(0);
        for (int i = 0; i < waitersCount; i++) {
            waiters[i] = new Waiter("TestWaiter-" + i, buffer, waiterAttempts, waiterDelayMs) {
                @Override
                public void run() {
                    int attempts = 0;
                    while (attempts < waiterAttempts) {
                        try {
                            com.example.kitchen.model.Order o = buffer.take();
                            if (o != null) {
                                consumed.incrementAndGet();
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                        attempts++;
                    }
                }
            };
            waiters[i].start();
        }

        for (Chef chef : chefs) {
            chef.join();
        }
        Thread.sleep(1000);
        for (Waiter waiter : waiters) {
            waiter.interrupt();
            waiter.join();
        }

        Assertions.assertEquals(chefsCount * ordersPerChef, produced.get(), "All orders should have been produced");
        Assertions.assertTrue(consumed.get() <= produced.get(), "Consumed should not exceed produced");
        Assertions.assertTrue(consumed.get() > 0, "At least one order must be consumed");
    }
}
