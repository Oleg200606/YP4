package com.example.demo.repository;

import com.example.demo.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByDeletedFalse();
    Optional<Order> findByIdAndDeletedFalse(Long id);
    List<Order> findByUserIdAndDeletedFalse(Long userId);
    List<Order> findByOrderNumber(String orderNumber);
    
    @Modifying
    @Query("UPDATE Order o SET o.deleted = true WHERE o.id = :id")
    void softDelete(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Order o SET o.deleted = true WHERE o.id IN :ids")
    void softDeleteAll(@Param("ids") List<Long> ids);
    
    @Query("SELECT o FROM Order o WHERE o.deleted = false ORDER BY o.orderDate DESC")
    List<Order> findAllActiveOrders();
}