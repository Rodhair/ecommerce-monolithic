package com.app.ecom.repository;

import com.app.ecom.dto.ProductResponse;
import com.app.ecom.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();

    //Custom query: obtain all products that are active, whose stock is higher than 0 and name is like keyword (1 coincidence)
    @Query("SELECT p FROM products p WHERE p.active = true AND p.stock > 0 AND LOWER(p.name) LIKE LOWER(CONCAT('%', ':keyword', '%'))")
    List<Product> searchProducts(@Param("keyword") String keyword);

}
