package com.example.demo.service;

import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.SportProduct;
import com.example.demo.model.User;

import java.util.List;

public interface CartService {
    Cart getOrCreateCart(User user);
    Cart getCartByUser(User user);
    Cart addToCart(User user, Long productId, Integer quantity);
    Cart updateCartItem(User user, Long productId, Integer quantity);
    Cart removeFromCart(User user, Long productId);
    void clearCart(User user);
    List<CartItem> getCartItems(User user);
    Cart getCartWithItems(User user);
}