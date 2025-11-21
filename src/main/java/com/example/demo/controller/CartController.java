package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.model.Cart;
import com.example.demo.service.CartService;
import com.example.demo.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/cart")
public class CartController {
    
    private static final Logger logger = LoggerFactory.getLogger(CartController.class);
    
    private final CartService cartService;
    private final UserService userService;

    @Autowired
    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }
    
    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
    
    @GetMapping
    public String showCart(Authentication authentication, Model model) {
        try {
            User user = getCurrentUser(authentication);
            Cart cart = cartService.getCartWithItems(user);
            model.addAttribute("cart", cart);
            model.addAttribute("totalPrice", cart != null ? cart.getTotalPrice() : 0);
            model.addAttribute("totalItems", cart != null ? cart.getTotalItems() : 0);
            return "store/cart";
        } catch (Exception e) {
            logger.error("Error loading cart", e);
            model.addAttribute("error", "Ошибка загрузки корзины: " + e.getMessage());
            return "store/cart";
        }
    }
    
    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        try {
            User user = getCurrentUser(authentication);
            cartService.addToCart(user, productId, quantity);
            redirectAttributes.addFlashAttribute("success", "Товар добавлен в корзину");
        } catch (Exception e) {
            logger.error("Error adding to cart", e);
            redirectAttributes.addFlashAttribute("error", "Ошибка добавления товара: " + e.getMessage());
        }
        
        return "redirect:/store";
    }
    
    @PostMapping("/update")
    public String updateCartItem(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        try {
            User user = getCurrentUser(authentication);
            cartService.updateCartItem(user, productId, quantity);
            redirectAttributes.addFlashAttribute("success", "Корзина обновлена");
        } catch (Exception e) {
            logger.error("Error updating cart", e);
            redirectAttributes.addFlashAttribute("error", "Ошибка обновления корзины: " + e.getMessage());
        }
        return "redirect:/cart";
    }
    
    @PostMapping("/remove")
    public String removeFromCart(
            @RequestParam Long productId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        try {
            User user = getCurrentUser(authentication);
            cartService.removeFromCart(user, productId);
            redirectAttributes.addFlashAttribute("success", "Товар удален из корзины");
        } catch (Exception e) {
            logger.error("Error removing from cart", e);
            redirectAttributes.addFlashAttribute("error", "Ошибка удаления товара: " + e.getMessage());
        }
        return "redirect:/cart";
    }
    
    @PostMapping("/clear")
    public String clearCart(Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            User user = getCurrentUser(authentication);
            cartService.clearCart(user);
            redirectAttributes.addFlashAttribute("success", "Корзина очищена");
        } catch (Exception e) {
            logger.error("Error clearing cart", e);
            redirectAttributes.addFlashAttribute("error", "Ошибка очистки корзины: " + e.getMessage());
        }
        return "redirect:/cart";
    }
}