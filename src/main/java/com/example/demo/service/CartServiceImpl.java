package com.example.demo.service.impl;

import com.example.demo.model.*;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.service.CartService;
import com.example.demo.service.SportProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartServiceImpl implements CartService {
    
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final SportProductService productService;
    
    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository, 
                          SportProductService productService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }
    
    @Override
    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart(user);
                    return cartRepository.save(newCart);
                });
    }
    
    @Override
    @Transactional(readOnly = true)
    public Cart getCartByUser(User user) {
        return cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found for user: " + user.getUsername()));
    }
    
    @Override
    public Cart addToCart(User user, Long productId, Integer quantity) {
        Cart cart = getOrCreateCart(user);
        SportProduct product = productService.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        // Проверяем доступное количество
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Not enough stock for product: " + product.getName());
        }
        
        // Ищем существующий элемент корзины
        Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);
        
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
        
        return cartRepository.findByUserIdWithItems(user.getId())
                .orElse(cart);
    }
    
    @Override
    public Cart updateCartItem(User user, Long productId, Integer quantity) {
        if (quantity <= 0) {
            return removeFromCart(user, productId);
        }
        
        Cart cart = getCartByUser(user);
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        SportProduct product = productService.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Not enough stock for product: " + product.getName());
        }
        
        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);
        
        return cartRepository.findByUserIdWithItems(user.getId())
                .orElse(cart);
    }
    
    @Override
    public Cart removeFromCart(User user, Long productId) {
        Cart cart = getCartByUser(user);
        cartItemRepository.deleteByCartIdAndProductId(cart.getId(), productId);
        return cartRepository.findByUserIdWithItems(user.getId())
                .orElse(cart);
    }
    
    @Override
    public void clearCart(User user) {
        Cart cart = getCartByUser(user);
        cartItemRepository.deleteAllByCartId(cart.getId());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CartItem> getCartItems(User user) {
        Cart cart = getCartByUser(user);
        return cartItemRepository.findByCartId(cart.getId());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Cart getCartWithItems(User user) {
        return cartRepository.findByUserIdWithItems(user.getId())
                .orElseThrow(() -> new RuntimeException("Cart not found for user: " + user.getUsername()));
    }
}