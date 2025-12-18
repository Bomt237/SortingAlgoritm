package com.bomt.SortingAlgo.repository;

import com.bomt.SortingAlgo.entity.Product;
import com.bomt.SortingAlgo.enums.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long> {
    List<Product> findByCategory(Category category);
    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);
}
