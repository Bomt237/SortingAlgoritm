package com.bomt.SortingAlgo.service;

import com.bomt.SortingAlgo.dto.ProductDTO;
import com.bomt.SortingAlgo.enums.Category;
import com.bomt.SortingAlgo.repository.ProductRepo;

import java.util.List;

public interface ProductService {

    ProductDTO createProduct(ProductDTO productDTO);
    ProductDTO getProductById(Long id);
    List<ProductDTO> getAllProduct();
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    void deleteProduct(Long id);
    List<ProductDTO> findByCategory(Category category);

    // sort methods
    List<ProductDTO> getAllProductsSortedByPriceAsc();
    List<ProductDTO> getAllProductsSortedByPriceDesc();
    List<ProductDTO> getAllProductsSortedByPriceCustom(String algorithm);
}
