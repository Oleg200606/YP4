package com.example.demo.controller;

import com.example.demo.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
public class OrderManagementController {
    
    private final OrderService orderService;
    
    @Autowired
    public OrderManagementController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @GetMapping
    public String listOrders(Model model) {
        var orders = orderService.findAll();
        model.addAttribute("orders", orders);
        return "admin/orders/list";
    }
    
    @GetMapping("/{id}")
    public String showOrder(@PathVariable Long id, Model model) {
        var order = orderService.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        model.addAttribute("order", order);
        return "admin/orders/details";
    }
    
    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, 
                                   @RequestParam String status,
                                   RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Статус заказа обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка обновления статуса: " + e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }
    
    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("success", "Заказ отменен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка отмены заказа: " + e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }
}