package com.quickcart.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Orders {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // GENERATED ORDER ID
    private String orderId;

    // USER ID
    private Long userId;

    // PRODUCT ID
    private Long productId;

    // PRODUCT QUANTITY
    private int quantity;

    // TOTAL PRICE
    private double totalPrice;

    // PAYMENT METHOD
    private String paymentMethod;

    // ORDER STATUS
    private String orderStatus;

    // DEFAULT CONSTRUCTOR
    public Orders() {
    }

    // PARAMETERIZED CONSTRUCTOR
    public Orders(
            Long id,

            String orderId,

            Long userId,

            Long productId,

            int quantity,

            double totalPrice,

            String paymentMethod,

            String orderStatus
    ) {

        this.id = id;

        this.orderId = orderId;

        this.userId = userId;

        this.productId = productId;

        this.quantity = quantity;

        this.totalPrice = totalPrice;

        this.paymentMethod = paymentMethod;

        this.orderStatus = orderStatus;
    }

    // GET ID
    public Long getId() {
        return id;
    }

    // SET ID
    public void setId(Long id) {
        this.id = id;
    }

    // GET ORDER ID
    public String getOrderId() {
        return orderId;
    }

    // SET ORDER ID
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    // GET USER ID
    public Long getUserId() {
        return userId;
    }

    // SET USER ID
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    // GET PRODUCT ID
    public Long getProductId() {
        return productId;
    }

    // SET PRODUCT ID
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    // GET QUANTITY
    public int getQuantity() {
        return quantity;
    }

    // SET QUANTITY
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // GET TOTAL PRICE
    public double getTotalPrice() {
        return totalPrice;
    }

    // SET TOTAL PRICE
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    // GET PAYMENT METHOD
    public String getPaymentMethod() {
        return paymentMethod;
    }

    // SET PAYMENT METHOD
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    // GET ORDER STATUS
    public String getOrderStatus() {
        return orderStatus;
    }

    // SET ORDER STATUS
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}