package com.bomt.SortingAlgo.controller;

import com.bomt.SortingAlgo.dto.ProductDTO;
import com.bomt.SortingAlgo.enums.Category;
import com.bomt.SortingAlgo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/product")
@CrossOrigin(origins = "*")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO createdProduct = productService.createProduct(productDTO);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO productDTO = productService.getProductById(id);
        return ResponseEntity.ok(productDTO);
    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProduct() {
        List<ProductDTO> products = productService.getAllProduct();
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductByCategory(
            @PathVariable String category) {
        String upperCategory = category.toUpperCase();

        // Vérifier que c'est une catégorie valide
        try {
            Category categoryEnum = Category.valueOf(upperCategory);
            List<ProductDTO> products = productService.findByCategory(categoryEnum);
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            // Liste des catégories valides pour le message d'erreur
            String validCategories = Arrays.stream(Category.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));

            return ResponseEntity.badRequest()
                    .body(null); // ou un DTO d'erreur
        }
    }

    @GetMapping("/sorted/price/asc")
    public ResponseEntity<List<ProductDTO>> getProductsSortedByPriceAsc() {
        return ResponseEntity.ok(productService.getAllProductsSortedByPriceAsc());
    }

    @GetMapping("/sorted/price/desc")
    public ResponseEntity<List<ProductDTO>> getProductsSortedByPriceDesc() {
        return ResponseEntity.ok(productService.getAllProductsSortedByPriceDesc());
    }

    @GetMapping("/sorted/price/custom")
    public ResponseEntity<List<ProductDTO>> getProductsSortedByCustomAlgorithm(
            @RequestParam(defaultValue = "bubble") String algorithm) {
        return ResponseEntity.ok(productService.getAllProductsSortedByPriceCustom(algorithm));
    }
}
