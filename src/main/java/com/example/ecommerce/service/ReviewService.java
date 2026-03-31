package com.example.ecommerce.service;

import com.example.ecommerce.entity.Review;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.ReviewRepository;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    /**
     * Lấy tất cả review của một sản phẩm, sắp xếp theo ngày mới nhất
     */
    public List<Review> getReviewsByProduct(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return List.of();
        return reviewRepository.findByProductOrderByCreatedAtDesc(product);
    }

    /**
     * Kiểm tra xem user đã review sản phẩm này chưa
     */
    public boolean hasUserReviewedProduct(Long productId, User user) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return false;
        Optional<Review> existing = reviewRepository.findByProductAndUser(product, user);
        return existing.isPresent();
    }

    /**
     * Tạo hoặc cập nhật một review
     */
    public Review createOrUpdateReview(Long productId, User user, Integer rating, String comment) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return null;

        // Kiểm tra xem user đã review sản phẩm này chưa
        Optional<Review> existingReview = reviewRepository.findByProductAndUser(product, user);
        
        Review review;
        if (existingReview.isPresent()) {
            // Cập nhật review hiện có
            review = existingReview.get();
            review.setRating(rating);
            review.setComment(comment);
        } else {
            // Tạo review mới
            review = new Review();
            review.setProduct(product);
            review.setUser(user);
            review.setRating(rating);
            review.setComment(comment);
        }

        review = reviewRepository.save(review);
        updateProductAverageRating(productId);
        return review;
    }

    /**
     * Xóa một review
     */
    public void deleteReview(Long reviewId, Long productId) {
        reviewRepository.deleteById(reviewId);
        updateProductAverageRating(productId);
    }

    /**
     * Lấy tất cả review của một người dùng
     */
    public List<Review> getUserReviews(User user) {
        return reviewRepository.findByUser(user);
    }

    /**
     * Lấy review theo ID
     */
    public Review getReviewById(Long reviewId) {
        return reviewRepository.findById(reviewId).orElse(null);
    }

    /**
     * Cập nhật rating trung bình của sản phẩm dựa trên các review
     */
    public void updateProductAverageRating(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return;

        Double averageRating = reviewRepository.getAverageRatingByProductId(productId);
        if (averageRating == null) {
            product.setRating(0.0);
        } else {
            // Làm tròn đến 1 chữ số thập phân
            product.setRating(Math.round(averageRating * 10.0) / 10.0);
        }
        productRepository.save(product);
    }

    /**
     * Lấy số lượng review của một sản phẩm
     */
    public Long getReviewCount(Long productId) {
        return reviewRepository.getReviewCountByProductId(productId);
    }

    /**
     * Lấy đánh giá trung bình của một sản phẩm
     */
    public Double getAverageRating(Long productId) {
        Double avg = reviewRepository.getAverageRatingByProductId(productId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    /**
     * Lấy số review 5* của một sản phẩm
     */
    public Long getFiveStarCount(Long productId) {
        return reviewRepository.getFiveStarReviewCount(productId);
    }

    /**
     * Lấy thống kê rating của một sản phẩm
     */
    public ReviewStats getReviewStats(Long productId) {
        Long totalReviews = getReviewCount(productId);
        Double avgRating = getAverageRating(productId);
        Long fiveStarCount = getFiveStarCount(productId);

        ReviewStats stats = new ReviewStats();
        stats.setTotalReviews(totalReviews != null ? totalReviews : 0L);
        stats.setAverageRating(avgRating != null ? avgRating : 0.0);
        stats.setFiveStarCount(fiveStarCount != null ? fiveStarCount : 0L);
        
        if (stats.getTotalReviews() > 0) {
            stats.setFiveStarPercentage((stats.getFiveStarCount() * 100.0) / stats.getTotalReviews());
        }
        
        return stats;
    }

    /**
     * Lớp hỗ trợ để lưu trữ thống kê đánh giá
     */
    public static class ReviewStats {
        private Long totalReviews;
        private Double averageRating;
        private Long fiveStarCount;
        private Double fiveStarPercentage;

        public Long getTotalReviews() { return totalReviews; }
        public void setTotalReviews(Long totalReviews) { this.totalReviews = totalReviews; }

        public Double getAverageRating() { return averageRating; }
        public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }

        public Long getFiveStarCount() { return fiveStarCount; }
        public void setFiveStarCount(Long fiveStarCount) { this.fiveStarCount = fiveStarCount; }

        public Double getFiveStarPercentage() { return fiveStarPercentage; }
        public void setFiveStarPercentage(Double fiveStarPercentage) { this.fiveStarPercentage = fiveStarPercentage; }
    }
}
