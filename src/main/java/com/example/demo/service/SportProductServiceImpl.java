package com.example.demo.service.impl;

import com.example.demo.model.SportProduct;
import com.example.demo.repository.SportProductRepository;
import com.example.demo.service.SportProductService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SportProductServiceImpl implements SportProductService {
    
    private final SportProductRepository productRepository;
    
    public SportProductServiceImpl(SportProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findAll() {
        return productRepository.findByDeletedFalse();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SportProduct> findById(Long id) {
        return productRepository.findByIdAndDeletedFalse(id);
    }
    
    @Override
    public SportProduct save(SportProduct product) {
        if (product.getDeleted() == null) {
            product.setDeleted(false);
        }
        return productRepository.save(product);
    }
    
    @Override
    public SportProduct update(Long id, SportProduct productDetails) {
        SportProduct existingProduct = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        existingProduct.setName(productDetails.getName());
        existingProduct.setDescription(productDetails.getDescription());
        existingProduct.setPrice(productDetails.getPrice());
        existingProduct.setStockQuantity(productDetails.getStockQuantity());
        existingProduct.setCategory(productDetails.getCategory());
        existingProduct.setBrand(productDetails.getBrand());
        existingProduct.setFlavor(productDetails.getFlavor());
        existingProduct.setWeight(productDetails.getWeight());
        existingProduct.setServings(productDetails.getServings());
        existingProduct.setImageUrl(productDetails.getImageUrl());
        existingProduct.setUpdatedAt(LocalDateTime.now());
        
        return productRepository.save(existingProduct);
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void softDeleteById(Long id) {
        productRepository.softDelete(id);
    }
    
    @Override
    @Transactional
    public void softDeleteAll(List<Long> ids) {
        productRepository.softDeleteAll(ids);
    }
    
    @Override
    @Transactional
    public void permanentDeleteAll() {
        productRepository.deleteAllDeleted();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findByCategory(String category) {
        return productRepository.findByDeletedFalseAndCategory(category);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findByBrand(String brand) {
        return productRepository.findByDeletedFalseAndBrand(brand);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByDeletedFalseAndPriceBetween(minPrice, maxPrice);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findByNameContaining(String name) {
        return productRepository.findByDeletedFalseAndNameContainingIgnoreCase(name);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findByCategoryAndMaxPrice(String category, BigDecimal maxPrice) {
        return productRepository.findByDeletedFalseAndCategoryAndPriceLessThanEqual(category, maxPrice);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findAllByPriceAsc() {
        return productRepository.findByDeletedFalseOrderByPriceAsc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findAllByPriceDesc() {
        return productRepository.findByDeletedFalseOrderByPriceDesc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SportProduct> findByFilters(String category, BigDecimal minPrice, BigDecimal maxPrice, String brand) {
        return productRepository.findByFilters(category, minPrice, maxPrice, brand);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> findAllCategories() {
        return productRepository.findAllCategories();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> findAllBrands() {
        return productRepository.findAllBrands();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long count() {
        return productRepository.count();
    }
    
    @Override
    @Transactional
    public void decreaseStock(Long productId, Integer quantity) {
        SportProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Not enough stock");
        }
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);
    }
    
    @Override
    @Transactional
    public void increaseStock(Long productId, Integer quantity) {
        SportProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
    }
}