package com.example.camel.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 注文データモデル
 */
public class Order implements Serializable {
    
    private String orderId;
    private String customerId;
    private String productName;
    private int quantity;
    private double amount;
    private LocalDateTime orderDate;
    private OrderStatus status;
    
    public enum OrderStatus {
        NEW, PROCESSING, COMPLETED, FAILED, RETRY
    }
    
    public Order() {
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.NEW;
    }
    
    public Order(String orderId, String customerId, String productName, int quantity, double amount) {
        this();
        this.orderId = orderId;
        this.customerId = customerId;
        this.productName = productName;
        this.quantity = quantity;
        this.amount = amount;
    }
    
    // Getters and Setters
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    public OrderStatus getStatus() {
        return status;
    }
    
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", amount=" + amount +
                ", status=" + status +
                '}';
    }
}

