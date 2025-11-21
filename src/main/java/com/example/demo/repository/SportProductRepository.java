package com.example.demo.repository;

import com.example.demo.model.SportProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface SportProductRepository extends JpaRepository<SportProduct, Long> {
    
    // Базовые методы
    List<SportProduct> findByDeletedFalse();
    Optional<SportProduct> findByIdAndDeletedFalse(Long id);
    
    // Методы фильтрации
    List<SportProduct> findByDeletedFalseAndCategory(String category);
    List<SportProduct> findByDeletedFalseAndBrand(String brand);
    List<SportProduct> findByDeletedFalseAndPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    List<SportProduct> findByDeletedFalseAndStockQuantityGreaterThan(Integer quantity);
    List<SportProduct> findByDeletedFalseAndNameContainingIgnoreCase(String name);
    List<SportProduct> findByDeletedFalseAndCategoryAndPriceLessThanEqual(String category, BigDecimal maxPrice);
    
    // Сортировка
    List<SportProduct> findByDeletedFalseOrderByPriceAsc();
    List<SportProduct> findByDeletedFalseOrderByPriceDesc();
    List<SportProduct> findByDeletedFalseOrderByNameAsc();
    
    // Поиск по нескольким критериям
    @Query("SELECT p FROM SportProduct p WHERE p.deleted = false AND " +
           "(:category IS NULL OR p.category = :category) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:brand IS NULL OR p.brand = :brand)")
    List<SportProduct> findByFilters(@Param("category") String category,
                                   @Param("minPrice") BigDecimal minPrice,
                                   @Param("maxPrice") BigDecimal maxPrice,
                                   @Param("brand") String brand);
    
    // Методы для мягкого удаления
    @Modifying
    @Query("UPDATE SportProduct p SET p.deleted = true WHERE p.id = :id")
    void softDelete(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE SportProduct p SET p.deleted = true WHERE p.id IN :ids")
    void softDeleteAll(@Param("ids") List<Long> ids);
    
    // Метод для физического удаления
    @Modifying
    @Query("DELETE FROM SportProduct p WHERE p.deleted = true")
    void deleteAllDeleted();
    
    // Получение уникальных категорий и брендов
    @Query("SELECT DISTINCT p.category FROM SportProduct p WHERE p.deleted = false")
    List<String> findAllCategories();
    
    @Query("SELECT DISTINCT p.brand FROM SportProduct p WHERE p.deleted = false")
    List<String> findAllBrands();
}