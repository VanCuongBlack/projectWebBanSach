package com.example.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.ecommerce.entity.Review;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    // Lấy tất cả review của một sản phẩm
    List<Review> findByProduct(Product product);
    
    // Lấy tất cả review của một sản phẩm, sắp xếp theo ngày mới nhất
    List<Review> findByProductOrderByCreatedAtDesc(Product product);
    
    // Lấy tất cả review của một người dùng
    List<Review> findByUser(User user);
    
    // Kiểm tra xem một người dùng đã review một sản phẩm chưa
    Optional<Review> findByProductAndUser(Product product, User user);
    
    // Lấy đánh giá trung bình của một sản phẩm
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId")
    Double getAverageRatingByProductId(@Param("productId") Long productId);
    
    // Lấy số lượng review của một sản phẩm
    @Query("SELECT COUNT(r) FROM Review r WHERE r.product.id = :productId")
    Long getReviewCountByProductId(@Param("productId") Long productId);
    
    // Lấy số review 5* của một sản phẩm
    @Query("SELECT COUNT(r) FROM Review r WHERE r.product.id = :productId AND r.rating = 5")
    Long getFiveStarReviewCount(@Param("productId") Long productId);
}
