
package com.example.ecommerce.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.ecommerce.entity.Product;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long>{
 // Tìm kiếm theo tên sách (case-insensitive)
 List<Product> findByNameContainingIgnoreCase(String name);
 
 // Tìm kiếm theo tên với sắp xếp theo giá tăng dần
 List<Product> findByNameContainingIgnoreCaseOrderByPriceAsc(String name);
 
 // Tìm kiếm theo tên với sắp xếp theo giá giảm dần
 List<Product> findByNameContainingIgnoreCaseOrderByPriceDesc(String name);
 
 // Lấy tất cả sách sắp xếp theo giá tăng dần
 List<Product> findAllByOrderByPriceAsc();
 
 // Lấy tất cả sách sắp xếp theo giá giảm dần
 List<Product> findAllByOrderByPriceDesc();
 
 // Lấy các sách bán chạy nhất (top bestsellers)
 List<Product> findAllByOrderBySalesCountDesc();
 
 // Tìm kiếm theo danh mục
 List<Product> findByCategory(String category);
 
 // Tìm kiếm theo danh mục và sắp xếp theo giá
 List<Product> findByCategoryOrderByPriceAsc(String category);
 
 List<Product> findByCategoryOrderByPriceDesc(String category);
 
 // Tìm kiếm theo tên và danh mục
 @Query("SELECT p FROM Product p WHERE " +
        "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
        "(:category IS NULL OR p.category = :category)")
 List<Product> searchByNameAndCategory(@Param("keyword") String keyword, @Param("category") String category);
}

