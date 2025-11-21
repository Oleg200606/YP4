package com.example.demo.controller.rest;

import com.example.demo.model.Cart;
import com.example.demo.model.User;
import com.example.demo.service.CartService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired; 
@RestController
@RequestMapping("/api/cart")

public class CartRestController {
    
    private final CartService cartService;
    private final UserService userService;


    @Autowired
    public CartRestController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }
    
    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
    
    @GetMapping
    public ResponseEntity<Cart> getCart(Authentication authentication) {
        User user = getCurrentUser(authentication);
        Cart cart = cartService.getCartWithItems(user);
        return ResponseEntity.ok(cart);
    }
    
    @PostMapping("/add")
    public ResponseEntity<Cart> addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            Authentication authentication) {
        
        User user = getCurrentUser(authentication);
        Cart cart = cartService.addToCart(user, productId, quantity);
        return ResponseEntity.ok(cart);
    }
    
    @PutMapping("/update")
    public ResponseEntity<Cart> updateCartItem(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            Authentication authentication) {
        
        User user = getCurrentUser(authentication);
        Cart cart = cartService.updateCartItem(user, productId, quantity);
        return ResponseEntity.ok(cart);
    }
    
    @DeleteMapping("/remove")
    public ResponseEntity<Cart> removeFromCart(
            @RequestParam Long productId,
            Authentication authentication) {
        
        User user = getCurrentUser(authentication);
        Cart cart = cartService.removeFromCart(user, productId);
        return ResponseEntity.ok(cart);
    }
    
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        User user = getCurrentUser(authentication);
        cartService.clearCart(user);
        return ResponseEntity.noContent().build();
    }
}