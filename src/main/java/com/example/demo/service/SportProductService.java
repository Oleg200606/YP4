package com.example.demo.service;

import com.example.demo.model.SportProduct;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface SportProductService {
    List<SportProduct> findAll();
    Optional<SportProduct> findById(Long id);
    SportProduct save(SportProduct product);
    SportProduct update(Long id, SportProduct product);
    void deleteById(Long id);
    void softDeleteById(Long id);
    void softDeleteAll(List<Long> ids);
    void permanentDeleteAll();
    
    // Фильтрация и сортировка
    List<SportProduct> findByCategory(String category);
    List<SportProduct> findByBrand(String brand);
    List<SportProduct> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    List<SportProduct> findByNameContaining(String name);
    List<SportProduct> findByCategoryAndMaxPrice(String category, BigDecimal maxPrice);
    List<SportProduct> findAllByPriceAsc();
    List<SportProduct> findAllByPriceDesc();
    List<SportProduct> findByFilters(String category, BigDecimal minPrice, BigDecimal maxPrice, String brand);
    
    // Утилиты
    List<String> findAllCategories();
    List<String> findAllBrands();
    long count();
    
    // Управление stock
    void decreaseStock(Long productId, Integer quantity);
    void increaseStock(Long productId, Integer quantity);
}