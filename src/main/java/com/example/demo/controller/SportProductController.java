package com.example.demo.controller;

import com.example.demo.model.SportProduct;
import com.example.demo.service.SportProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Autowired; 
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/products")

public class SportProductController {
    
    private final SportProductService productService;

    @Autowired
    public SportProductController(SportProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public String listProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean showDeleted,
            Model model) {
        
        List<SportProduct> products;
        
        if (category != null && !category.isEmpty()) {
            products = productService.findByCategory(category);
        } else if (brand != null && !brand.isEmpty()) {
            products = productService.findByBrand(brand);
        } else if (minPrice != null && maxPrice != null) {
            products = productService.findByPriceBetween(minPrice, maxPrice);
        } else if (name != null && !name.isEmpty()) {
            products = productService.findByNameContaining(name);
        } else if (showDeleted != null && showDeleted) {
            // Для админки - показываем все товары
            products = productService.findAll();
        } else {
            products = productService.findAll();
        }
        
        model.addAttribute("products", products);
        model.addAttribute("categories", productService.findAllCategories());
        model.addAttribute("brands", productService.findAllBrands());
        model.addAttribute("currentCategory", category);
        model.addAttribute("currentBrand", brand);
        model.addAttribute("currentName", name);
        model.addAttribute("showDeleted", showDeleted != null ? showDeleted : false);
        
        return "admin/products/list";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new SportProduct());
        model.addAttribute("categories", List.of("Протеин", "Аминокислоты", "Витамины", "Жиросжигатели", "Предтренировочные", "Креатин"));
        return "admin/products/create";
    }
    
    @PostMapping
    public String createProduct(@Valid @ModelAttribute("product") SportProduct product, 
                              BindingResult result, 
                              Model model,
                              RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            model.addAttribute("categories", List.of("Протеин", "Аминокислоты", "Витамины", "Жиросжигатели", "Предтренировочные", "Креатин"));
            return "admin/products/create";
        }
        
        try {
            product.setDeleted(false);
            productService.save(product);
            redirectAttributes.addFlashAttribute("success", "Товар успешно создан!");
            return "redirect:/admin/products";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при создании товара: " + e.getMessage());
            model.addAttribute("categories", List.of("Протеин", "Аминокислоты", "Витамины", "Жиросжигатели", "Предтренировочные", "Креатин"));
            return "admin/products/create";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        SportProduct product = productService.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        model.addAttribute("product", product);
        model.addAttribute("categories", List.of("Протеин", "Аминокислоты", "Витамины", "Жиросжигатели", "Предтренировочные", "Креатин"));
        return "admin/products/edit";
    }
    
    @PostMapping("/{id}")
    public String updateProduct(@PathVariable Long id, 
                               @Valid @ModelAttribute("product") SportProduct productDetails, 
                               BindingResult result, 
                               Model model,
                               RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            model.addAttribute("categories", List.of("Протеин", "Аминокислоты", "Витамины", "Жиросжигатели", "Предтренировочные", "Креатин"));
            return "admin/products/edit";
        }
        
        try {
            productService.update(id, productDetails);
            redirectAttributes.addFlashAttribute("success", "Товар успешно обновлен!");
            return "redirect:/admin/products";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при обновлении товара: " + e.getMessage());
            model.addAttribute("categories", List.of("Протеин", "Аминокислоты", "Витамины", "Жиросжигатели", "Предтренировочные", "Креатин"));
            return "admin/products/edit";
        }
    }
    
    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.softDeleteById(id);
            redirectAttributes.addFlashAttribute("success", "Товар перемещен в корзину!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении товара: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
    
    @PostMapping("/delete-multiple")
    public String deleteMultipleProducts(@RequestParam("ids") String ids, RedirectAttributes redirectAttributes) {
        try {
            if (ids != null && !ids.isEmpty()) {
                List<Long> idList = Arrays.stream(ids.split(","))
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
                productService.softDeleteAll(idList);
                redirectAttributes.addFlashAttribute("success", "Выбранные товары перемещены в корзину!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении товаров: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
    
    @PostMapping("/permanent-delete")
    public String permanentDeleteAll(RedirectAttributes redirectAttributes) {
        try {
            productService.permanentDeleteAll();
            redirectAttributes.addFlashAttribute("success", "Корзина очищена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при очистке корзины: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
}