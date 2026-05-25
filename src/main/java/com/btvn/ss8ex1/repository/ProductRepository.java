package com.btvn.ss8ex1.repository;

import com.btvn.ss8ex1.model.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);

    @Modifying
    @Query("UPDATE Product p SET p.quantity = p.quantity + :qty WHERE p.sku = :sku")
    int stockIn(@Param("sku") String sku, @Param("qty") Integer qty);

    @Modifying
    @Query("UPDATE Product p SET p.quantity = p.quantity - :qty WHERE p.sku = :sku AND p.quantity >= :qty")
    int stockOut(@Param("sku") String sku, @Param("qty") Integer qty);

    @Query("SELECT SUM(p.quantity) FROM Product p")
    Long getTotalQuantity();

    @Query("SELECT SUM(p.quantity * p.price) FROM Product p")
    Double getTotalValue();
}
