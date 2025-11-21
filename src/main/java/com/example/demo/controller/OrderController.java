package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.OrderService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Autowired; 
@Controller
@RequestMapping("/orders")

public class OrderController {
    
    private final OrderService orderService;
    private final UserService userService;


    @Autowired
    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }
    
    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
    
    @GetMapping
    public String showUserOrders(Authentication authentication, Model model) {
        User user = getCurrentUser(authentication);
        var orders = orderService.findByUser(user);
        model.addAttribute("orders", orders);
        return "store/orders";
    }
    
    @GetMapping("/{id}")
    public String showOrder(@PathVariable Long id, Authentication authentication, Model model) {
        User user = getCurrentUser(authentication);
        var order = orderService.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // Проверяем, что заказ принадлежит пользователю (или это админ)
        if (!order.getUser().getId().equals(user.getId()) && 
            !authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "error/access-denied";
        }
        
        model.addAttribute("order", order);
        return "store/order-details";
    }
    
    @PostMapping("/create")
    public String createOrder(
            @RequestParam String shippingAddress,
            @RequestParam String customerName,
            @RequestParam String customerEmail,
            @RequestParam String customerPhone,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        try {
            User user = getCurrentUser(authentication);
            var order = orderService.createOrder(user, shippingAddress, customerName, customerEmail, customerPhone);
            redirectAttributes.addFlashAttribute("success", "Заказ успешно создан! Номер заказа: " + order.getOrderNumber());
            return "redirect:/orders/" + order.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка создания заказа: " + e.getMessage());
            return "redirect:/cart";
        }
    }
    
    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("success", "Заказ успешно отменен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка отмены заказа: " + e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}