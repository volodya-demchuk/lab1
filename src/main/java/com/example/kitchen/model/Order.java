package com.example.kitchen.model;

/**
 * Simple immutable Order object.
 */
public class Order {
    private final int id;
    private final String dish;

    public Order(int id, String dish) {
        this.id = id;
        this.dish = dish;
    }

    public int getId() {
        return id;
    }

    public String getDish() {
        return dish;
    }

    @Override
    public String toString() {
        return "Order{" + "id=" + id + ", dish='" + dish + '\'' + '}';
    }
}
