package com.example.demo.controller;

import com.example.demo.model.SportProduct;
import com.example.demo.service.SportProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired; 
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/store")

public class StoreController {
    
    private final SportProductService productService;

    @Autowired
    public StoreController(SportProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public String showProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sort,
            Model model) {
        
        List<SportProduct> products;
        
        if (search != null && !search.isEmpty()) {
            products = productService.findByNameContaining(search);
        } else if (category != null && !category.isEmpty()) {
            products = productService.findByCategory(category);
        } else if (brand != null && !brand.isEmpty()) {
            products = productService.findByBrand(brand);
        } else if (minPrice != null && maxPrice != null) {
            products = productService.findByPriceBetween(minPrice, maxPrice);
        } else if ("price_asc".equals(sort)) {
            products = productService.findAllByPriceAsc();
        } else if ("price_desc".equals(sort)) {
            products = productService.findAllByPriceDesc();
        } else {
            products = productService.findAll();
        }
        
        model.addAttribute("products", products);
        model.addAttribute("categories", productService.findAllCategories());
        model.addAttribute("brands", productService.findAllBrands());
        model.addAttribute("currentCategory", category);
        model.addAttribute("currentBrand", brand);
        model.addAttribute("currentSearch", search);
        
        return "store/products";
    }
    
    @GetMapping("/product/{id}")
    public String showProduct(@PathVariable Long id, Model model) {
        SportProduct product = productService.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        model.addAttribute("product", product);
        return "store/product-details";
    }
    
    @GetMapping("/category/{category}")
    public String showProductsByCategory(@PathVariable String category, Model model) {
        List<SportProduct> products = productService.findByCategory(category);
        model.addAttribute("products", products);
        model.addAttribute("categories", productService.findAllCategories());
        model.addAttribute("brands", productService.findAllBrands());
        model.addAttribute("currentCategory", category);
        return "store/products";
    }
}
