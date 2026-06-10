package com.example.foodorderapp;

import java.util.List;

public class Order {
    private int id;
    private String orderTime;
    private double totalPrice;
    private List<CartItem> items;

    public Order(int id, String orderTime, double totalPrice, List<CartItem> items) {
        this.id = id;
        this.orderTime = orderTime;
        this.totalPrice = totalPrice;
        this.items = items;
    }

    public int getId() { return id; }
    public String getOrderTime() { return orderTime; }
    public double getTotalPrice() { return totalPrice; }
    public List<CartItem> getItems() { return items; }
}