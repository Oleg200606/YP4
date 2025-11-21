package com.example.demo.controller.rest;

import com.example.demo.model.SportProduct;
import com.example.demo.service.SportProductService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired; 
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")

public class SportProductRestController {
    
    private final SportProductService productService;
    @Autowired
    public SportProductRestController(SportProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public ResponseEntity<List<SportProduct>> getAllProducts() {
        List<SportProduct> products = productService.findAll();
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SportProduct> getProductById(@PathVariable Long id) {
        Optional<SportProduct> product = productService.findById(id);
        return product.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<SportProduct> createProduct(@Valid @RequestBody SportProduct product) {
        try {
            product.setDeleted(false);
            SportProduct savedProduct = productService.save(product);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<SportProduct> updateProduct(@PathVariable Long id, 
                                                     @Valid @RequestBody SportProduct productDetails) {
        try {
            SportProduct updatedProduct = productService.update(id, productDetails);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            productService.softDeleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Дополнительные endpoints для фильтрации
    @GetMapping("/category/{category}")
    public ResponseEntity<List<SportProduct>> getProductsByCategory(@PathVariable String category) {
        List<SportProduct> products = productService.findByCategory(category);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/brand/{brand}")
    public ResponseEntity<List<SportProduct>> getProductsByBrand(@PathVariable String brand) {
        List<SportProduct> products = productService.findByBrand(brand);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<SportProduct>> searchProducts(@RequestParam String name) {
        List<SportProduct> products = productService.findByNameContaining(name);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/price-range")
    public ResponseEntity<List<SportProduct>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice, 
            @RequestParam BigDecimal maxPrice) {
        List<SportProduct> products = productService.findByPriceBetween(minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = productService.findAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/brands")
    public ResponseEntity<List<String>> getAllBrands() {
        List<String> brands = productService.findAllBrands();
        return ResponseEntity.ok(brands);
    }
}