package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Coupon;
import com.example.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    
    /**
     * Tìm mã giảm giá theo code
     */
    Optional<Coupon> findByCode(String code);
    
    /**
     * Lấy tất cả mã giảm giá của một người dùng
     */
    List<Coupon> findByUser(User user);
    
    /**
     * Lấy mã giảm giá còn hiệu lực của người dùng
     */
    @Query("SELECT c FROM Coupon c WHERE c.user = :user AND c.isUsed = false AND (c.expiresAt > :now OR c.expiresAt IS NULL)")
    List<Coupon> findValidCouponsByUser(@Param("user") User user, @Param("now") LocalDateTime now);
    
    /**
     * Kiểm tra mã giảm giá có tồn tại không
     */
    boolean existsByCode(String code);
    
    /**
     * Lấy tất cả mã giảm giá chưa sử dụng
     */
    List<Coupon> findByIsUsedFalse();
}
