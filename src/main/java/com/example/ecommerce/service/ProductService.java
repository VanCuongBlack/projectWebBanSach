package com.example.ecommerce.service;

import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    /**
     * Make category string consistent: trim whitespace, remove leading/trailing commas/spaces.
     * Can be safely called by other components.
     */
    public String normalizeCategory(String category) {
        if (category == null) return null;
        String c = category.trim();
        // strip any leading and trailing commas/spaces
        c = c.replaceAll("^[,\\s]+", ""); // remove leading
        c = c.replaceAll("[,\\s]+$", ""); // remove trailing
        return c;
    }

    public Product createProduct(Product product) {
        if (product.getCategory() != null) {
            product.setCategory(normalizeCategory(product.getCategory()));
        }
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) return null;

        if (productDetails.getName() != null) product.setName(productDetails.getName());
        if (productDetails.getPrice() != null) product.setPrice(productDetails.getPrice());
        if (productDetails.getQuantity() != null) product.setQuantity(productDetails.getQuantity());
        if (productDetails.getDescription() != null) product.setDescription(productDetails.getDescription());
        if (productDetails.getImageUrl() != null) product.setImageUrl(productDetails.getImageUrl());
        if (productDetails.getRating() != null) product.setRating(productDetails.getRating());
        if (productDetails.getCategory() != null) {
            product.setCategory(normalizeCategory(productDetails.getCategory()));
        }
        if (productDetails.getSalesCount() != null) product.setSalesCount(productDetails.getSalesCount());

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // =============== SEARCH & FILTER ===============
    
    /**
     * Tìm kiếm sách theo tên
     */
    public List<Product> searchByName(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return getAllProducts();
        }
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }

    /**
     * Tìm kiếm và sắp xếp theo giá tăng dần
     */
    public List<Product> searchByNameSortByPriceAsc(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return productRepository.findAllByOrderByPriceAsc();
        }
        return productRepository.findByNameContainingIgnoreCaseOrderByPriceAsc(keyword);
    }

    /**
     * Tìm kiếm và sắp xếp theo giá giảm dần
     */
    public List<Product> searchByNameSortByPriceDesc(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return productRepository.findAllByOrderByPriceDesc();
        }
        return productRepository.findByNameContainingIgnoreCaseOrderByPriceDesc(keyword);
    }

    /**
     * Lấy danh sách sách bán chạy (top bestsellers)
     */
    public List<Product> getBestsellingProducts() {
        return productRepository.findAllByOrderBySalesCountDesc()
            .stream()
            .limit(6) // Lấy top 6 sách bán chạy
            .collect(Collectors.toList());
    }

    /**
     * Lấy danh sách các danh mục sách
     */
    public List<String> getAllCategories() {
        return productRepository.findAll()
            .stream()
            .map(Product::getCategory)
            .map(this::normalizeCategory)
            .filter(cat -> cat != null && !cat.isEmpty())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    /**
     * Lọc sách theo danh mục
     */
    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.isEmpty()) {
            return getAllProducts();
        }
        return productRepository.findByCategory(category);
    }

    /**
     * Lọc sách theo danh mục và sắp xếp theo giá tăng dần
     */
    public List<Product> getProductsByCategorySortAsc(String category) {
        if (category == null || category.isEmpty()) {
            return productRepository.findAllByOrderByPriceAsc();
        }
        return productRepository.findByCategoryOrderByPriceAsc(category);
    }

    /**
     * Lọc sách theo danh mục và sắp xếp theo giá giảm dần
     */
    public List<Product> getProductsByCategorySortDesc(String category) {
        if (category == null || category.isEmpty()) {
            return productRepository.findAllByOrderByPriceDesc();
        }
        return productRepository.findByCategoryOrderByPriceDesc(category);
    }

    /**
     * Tìm kiếm sách theo tên và danh mục
     */
    public List<Product> searchByNameAndCategory(String keyword, String category, String sortBy) {
        List<Product> results;
        
        // Nếu keyword null hoặc rỗng, tìm kiếm theo danh mục
        if (keyword == null || keyword.trim().isEmpty()) {
            if (category != null && !category.trim().isEmpty()) {
                if ("price_asc".equals(sortBy)) {
                    results = productRepository.findByCategoryOrderByPriceAsc(category);
                } else if ("price_desc".equals(sortBy)) {
                    results = productRepository.findByCategoryOrderByPriceDesc(category);
                } else {
                    results = productRepository.findByCategory(category);
                }
            } else {
                results = productRepository.findAll();
            }
        } else {
            // Nếu có keyword, tìm kiếm theo tên và danh mục
            results = productRepository.searchByNameAndCategory(keyword.trim(), category);
        }
        
        // Áp dụng sắp xếp
        if ("price_asc".equals(sortBy)) {
            results.sort((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()));
        } else if ("price_desc".equals(sortBy)) {
            results.sort((p1, p2) -> p2.getPrice().compareTo(p1.getPrice()));
        } else if ("bestseller".equals(sortBy)) {
            results.sort((p1, p2) -> p2.getSalesCount().compareTo(p1.getSalesCount()));
        }
        
        return results;
    }

    /**
     * Tăng số lượng bán của sản phẩm (gọi khi có đơn hàng được xác nhận)
     */
    public void incrementSalesCount(Long productId, Integer quantity) {
        Product product = getProductById(productId);
        if (product != null) {
            product.setSalesCount(product.getSalesCount() + quantity);
            productRepository.save(product);
        }
    }
}

