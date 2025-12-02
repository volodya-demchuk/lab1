package com.example.kitchen;

import com.example.kitchen.buffer.OrderBufferNoSync;
import com.example.kitchen.buffer.OrderBufferSync;
import com.example.kitchen.workers.Chef;
import com.example.kitchen.workers.Waiter;

/**
 * Main application. All variables are defined here as required by the task.
 *
 * Demonstrates:
 *  1) Incorrect behavior without synchronization (OrderBufferNoSync)
 *  2) Correct behavior using wait/notify (OrderBufferSync)
 *
 * Usage: run main. Observe console output.
 */
public class App {
    public static void main(String[] args) {
        final int capacity = 3;
        final int chefsCount = 2;
        final int waitersCount = 3;
        final int ordersPerChef = 10;
        final long chefDelayMs = 50;
        final long waiterDelayMs = 80;
        final int waiterAttempts = (chefsCount * ordersPerChef) + 10;

        System.out.println("=== RUNNING UNSYNCHRONIZED DEMO ===");
        runUnsynchronizedDemo(capacity, chefsCount, waitersCount, ordersPerChef, chefDelayMs, waiterDelayMs, waiterAttempts);

        // Short pause between demos
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n=== RUNNING SYNCHRONIZED DEMO (wait/notify) ===");
        runSynchronizedDemo(capacity, chefsCount, waitersCount, ordersPerChef, chefDelayMs, waiterDelayMs, waiterAttempts);
    }

    private static void runUnsynchronizedDemo(int capacity, int chefsCount, int waitersCount, int ordersPerChef,
                                             long chefDelayMs, long waiterDelayMs, int waiterAttempts) {
        OrderBufferNoSync buffer = new OrderBufferNoSync(capacity);

        Chef[] chefs = new Chef[chefsCount];
        for (int i = 0; i < chefsCount; i++) {
            chefs[i] = new Chef(i + 1, "Dish", ordersPerChef, buffer, chefDelayMs);
            chefs[i].start();
        }

        Waiter[] waiters = new Waiter[waitersCount];
        for (int i = 0; i < waitersCount; i++) {
            waiters[i] = new Waiter("Waiter-NoSync-" + (i + 1), buffer, waiterAttempts, waiterDelayMs);
            waiters[i].start();
        }

        // join threads
        for (Chef chef : chefs) {
            try {
                chef.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        for (Waiter waiter : waiters) {
            try {
                waiter.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("Unsynchronized demo finished. Buffer size: " + buffer.size());
    }

    private static void runSynchronizedDemo(int capacity, int chefsCount, int waitersCount, int ordersPerChef,
                                            long chefDelayMs, long waiterDelayMs, int waiterAttempts) {
        OrderBufferSync buffer = new OrderBufferSync(capacity);

        Chef[] chefs = new Chef[chefsCount];
        for (int i = 0; i < chefsCount; i++) {
            chefs[i] = new Chef(i + 1, "Dish", ordersPerChef, buffer, chefDelayMs);
            chefs[i].start();
        }

        Waiter[] waiters = new Waiter[waitersCount];
        for (int i = 0; i < waitersCount; i++) {
            waiters[i] = new Waiter("Waiter-Sync-" + (i + 1), buffer, waiterAttempts, waiterDelayMs);
            waiters[i].start();
        }

        for (Chef chef : chefs) {
            try {
                chef.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        for (Waiter waiter : waiters) {
            waiter.interrupt();
            try {
                waiter.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("Synchronized demo finished. Buffer size: " + buffer.size());
    }
}
