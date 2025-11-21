package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.User;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order createOrder(User user, String shippingAddress, String customerName, String customerEmail, String customerPhone);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    List<Order> findByUser(User user);
    Order updateOrderStatus(Long orderId, String status);
    void cancelOrder(Long orderId);
    void softDeleteOrder(Long id);
    void softDeleteAllOrders(List<Long> ids);
}