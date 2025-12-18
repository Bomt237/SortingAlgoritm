package com.bomt.SortingAlgo.service.Impl;

import com.bomt.SortingAlgo.dto.ProductDTO;
import com.bomt.SortingAlgo.entity.Product;
import com.bomt.SortingAlgo.enums.Category;
import com.bomt.SortingAlgo.exception.ProductNotFoundException;
import com.bomt.SortingAlgo.mapper.ProductMapper;
import com.bomt.SortingAlgo.repository.ProductRepo;
import com.bomt.SortingAlgo.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepo productRepo;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepo productRepo, ProductMapper productMapper) {
        this.productRepo = productRepo;
        this.productMapper = productMapper;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = productMapper.toEntity(productDTO);
        Product savedProduct = productRepo.save(product);
        return productMapper.toDto(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product non trouvé avec l'ID: " + id));
        return productMapper.toDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProduct() {
        return productRepo.findAll()
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        // 1. On récupère l'entité existante (attachée à la session Hibernate)
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product non trouvé avec l'ID: " + id));

        // 2. On met à jour l'entité existante avec les données du DTO
        // Le mapper va modifier les champs de l'objet 'product' directement
        productMapper.updateEntityFromDto(productDTO, product);

        // 3. On s'assure que l'ID ne change pas (au cas où le DTO contient un ID différent)
        product.setId(id);

        // Pas besoin de faire productRepo.save() explicitement avec @Transactional,
        // mais on le laisse pour récupérer l'objet final proprement.
        return productMapper.toDto(productRepo.save(product));
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepo.existsById(id)) {
            throw new ProductNotFoundException("Produit non trouvé avec l'ID : " + id);
        }
        productRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> findByCategory(Category category) {
        return productRepo.findByCategory(category)
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProductsSortedByPriceAsc() {
        List<Product> products = productRepo.findAll();
        return bubbleSortByPriceAsc(products)
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProductsSortedByPriceDesc() {
        List<Product> products = productRepo.findAll();
        return quickSortByPriceDesc(products)
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProductsSortedByPriceCustom(String algorithm) {
        List<Product> products = productRepo.findAll();

        List<Product> sortedProducts = switch (algorithm.toLowerCase()) {
            case "bubble" -> bubbleSortByPriceAsc(products);
            case "quick" -> quickSortByPriceAsc(products);
            case "merge" -> mergeSortByPriceAsc(products);
            case "selection" -> selectionSortByPriceAsc(products);
            case "insertion" -> insertionSortByPriceAsc(products);
            default -> products; // Pas de tri
        };

        return sortedProducts.stream()
                .map(productMapper::toDto)
                .toList();
    }

    // Algorithm Implementation

    private List<Product> bubbleSortByPriceAsc(List<Product> products) {
        List<Product> sorted = new ArrayList<>(products);
        int n = sorted.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (sorted.get(j).getPrice().compareTo(sorted.get(j + 1).getPrice()) > 0) {
                    // Échange
                    Product temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        return sorted;
    }

    private List<Product> quickSortByPriceDesc(List<Product> products) {
        List<Product> sorted = new ArrayList<>(products);
        quickSortDesc(sorted, 0, sorted.size() - 1);
        return sorted;
    }

    private void quickSortDesc(List<Product> products, int low, int high) {
        if (low < high) {
            int pi = partitionDesc(products, low, high);
            quickSortDesc(products, low, pi - 1);
            quickSortDesc(products, pi + 1, high);
        }
    }

    private int partitionDesc(List<Product> products, int low, int high) {
        BigDecimal pivot = products.get(high).getPrice();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (products.get(j).getPrice().compareTo(pivot) > 0) {
                i++;
                Product temp = products.get(i);
                products.set(i, products.get(j));
                products.set(j, temp);
            }
        }
        Product temp = products.get(i + 1);
        products.set(i + 1, products.get(high));
        products.set(high, temp);

        return i + 1;
    }

    private List<Product> quickSortByPriceAsc(List<Product> products) {
        List<Product> sorted = new ArrayList<>(products);
        quickSortAsc(sorted, 0, sorted.size() - 1);
        return sorted;
    }

    private void quickSortAsc(List<Product> products, int low, int high) {
        if (low < high) {
            int pi = partitionAsc(products, low, high);
            quickSortAsc(products, low, pi - 1);
            quickSortAsc(products, pi + 1, high);
        }
    }

    private int partitionAsc(List<Product> products, int low, int high) {
        BigDecimal pivot = products.get(high).getPrice();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (products.get(j).getPrice().compareTo(pivot) < 0) {
                i++;
                Product temp = products.get(i);
                products.set(i, products.get(j));
                products.set(j, temp);
            }
        }

        Product temp = products.get(i + 1);
        products.set(i + 1, products.get(high));
        products.set(high, temp);

        return i + 1;
    }

    private List<Product> mergeSortByPriceAsc(List<Product> products) {
        if (products.size() <= 1) {
            return new ArrayList<>(products);
        }

        int mid = products.size() / 2;
        List<Product> left = mergeSortByPriceAsc(products.subList(0, mid));
        List<Product> right = mergeSortByPriceAsc(products.subList(mid, products.size()));

        return merge(left, right);
    }

    private List<Product> merge(List<Product> left, List<Product> right) {
        List<Product> merged = new ArrayList<>();
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            if (left.get(i).getPrice().compareTo(right.get(j).getPrice()) < 0) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }

        while (i < left.size()) {
            merged.add(left.get(i++));
        }

        while (j < right.size()) {
            merged.add(right.get(j++));
        }

        return merged;
    }


    private List<Product> selectionSortByPriceAsc(List<Product> products) {
        List<Product> sorted = new ArrayList<>(products);
        int n = sorted.size();

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (sorted.get(j).getPrice().compareTo(sorted.get(minIdx).getPrice()) < 0) {
                    minIdx = j;
                }
            }

            Product temp = sorted.get(minIdx);
            sorted.set(minIdx, sorted.get(i));
            sorted.set(i, temp);
        }

        return sorted;
    }

    private List<Product> insertionSortByPriceAsc(List<Product> products) {
        List<Product> sorted = new ArrayList<>(products);

        for (int i = 1; i < sorted.size(); i++) {
            Product key = sorted.get(i);
            int j = i - 1;

            while (j >= 0 && sorted.get(j).getPrice().compareTo(key.getPrice()) > 0) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }
            sorted.set(j + 1, key);
        }

        return sorted;
    }

}