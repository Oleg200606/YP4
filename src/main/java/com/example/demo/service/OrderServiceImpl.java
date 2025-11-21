package com.example.demo.service.impl;

import com.example.demo.model.*;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.OrderItemRepository;
import com.example.demo.service.OrderService;
import com.example.demo.service.CartService;
import com.example.demo.service.SportProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final SportProductService productService;
    
    public OrderServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                           CartService cartService, SportProductService productService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartService = cartService;
        this.productService = productService;
    }
    
    @Override
    @Transactional
    public Order createOrder(User user, String shippingAddress, String customerName, String customerEmail, String customerPhone) {
        Cart cart = cartService.getCartWithItems(user);
        
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot create order: cart is empty");
        }
        
        // Создаем заказ
        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(shippingAddress);
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setCustomerPhone(customerPhone);
        order.setStatus("PENDING");
        
        Order savedOrder = orderRepository.save(order);
        
        // Создаем элементы заказа и обновляем stock
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getProduct().getPrice());
            
            orderItemRepository.save(orderItem);
            
            // Уменьшаем количество товара на складе
            productService.decreaseStock(cartItem.getProduct().getId(), cartItem.getQuantity());
        }
        
        // Рассчитываем общую сумму
        savedOrder.setTotalAmount(savedOrder.calculateTotalAmount());
        orderRepository.save(savedOrder);
        
        // Очищаем корзину
        cartService.clearCart(user);
        
        return savedOrder;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findByIdAndDeletedFalse(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAllActiveOrders();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUser(User user) {
        return orderRepository.findByUserIdAndDeletedFalse(user.getId());
    }
    
    @Override
    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findByIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findByIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
        
        // Возвращаем товары на склад
        for (OrderItem orderItem : order.getOrderItems()) {
            productService.increaseStock(orderItem.getProduct().getId(), orderItem.getQuantity());
        }
        
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public void softDeleteOrder(Long id) {
        orderRepository.softDelete(id);
    }
    
    @Override
    @Transactional
    public void softDeleteAllOrders(List<Long> ids) {
        orderRepository.softDeleteAll(ids);
    }
}