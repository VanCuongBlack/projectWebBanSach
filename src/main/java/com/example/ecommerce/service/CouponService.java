package com.example.ecommerce.service;

import com.example.ecommerce.entity.Coupon;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class CouponService {
    
    private final CouponRepository couponRepository;
    
    /**
     * Tạo mã giảm giá mới cho người dùng
     */
    public Coupon createCoupon(User user, Coupon.DiscountType type, Double value, LocalDateTime expiresAt) {
        String code = generateUniqueCode();
        
        Coupon coupon = Coupon.builder()
                .code(code)
                .user(user)
                .discountType(type)
                .discountValue(value)
                .expiresAt(expiresAt)
                .isUsed(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return couponRepository.save(coupon);
    }
    
    /**
     * Tạo mã giảm giá 20% cho user mới
     */
    public Coupon createWelcomeCoupon(User user) {
        // Welcome coupon: 20% cho đơn hàng đầu tiên, không có hạn sử dụng
        return createCoupon(user, Coupon.DiscountType.PERCENTAGE, 20.0, null);
    }
    
    /**
     * Tạo mã giảm giá ngẫu nhiên (10-20% hoặc 10k-40k)
     */
    public Coupon createRandomCoupon(User user) {
        Random random = new Random();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(15);
        
        // 50% khả năng là % hoặc tiền
        if (random.nextBoolean()) {
            // Giảm theo % (10-20%)
            Double discount = 10.0 + (random.nextDouble() * 10.0);
            return createCoupon(user, Coupon.DiscountType.PERCENTAGE, discount, expiresAt);
        } else {
            // Giảm theo tiền (10k-40k)
            Double discount = 10000.0 + (random.nextDouble() * 30000.0);
            return createCoupon(user, Coupon.DiscountType.FIXED_AMOUNT, discount, expiresAt);
        }
    }
    
    /**
     * Phát mã giảm giá ngẫu nhiên cho tất cả người dùng
     */
    public List<Coupon> distributeRandomCoupons(List<User> users) {
        List<Coupon> coupons = new ArrayList<>();
        for (User user : users) {
            Coupon coupon = createRandomCoupon(user);
            coupons.add(coupon);
        }
        return coupons;
    }
    
    /**
     * Lấy tất cả mã giảm giá của người dùng
     */
    public List<Coupon> getUserCoupons(User user) {
        return couponRepository.findByUser(user);
    }
    
    /**
     * Lấy mã giảm giá còn hiệu lực
     */
    public List<Coupon> getValidCoupons(User user) {
        return couponRepository.findValidCouponsByUser(user, LocalDateTime.now());
    }
    
    /**
     * Tìm mã giảm giá theo code
     */
    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCode(code).orElse(null);
    }
    
    /**
     * Sử dụng mã giảm giá
     */
    public boolean useCoupon(String code) {
        Coupon coupon = getCouponByCode(code);
        if (coupon != null && coupon.isValid()) {
            coupon.setIsUsed(true);
            coupon.setUpdatedAt(LocalDateTime.now());
            couponRepository.save(coupon);
            return true;
        }
        return false;
    }
    
    /**
     * Tính toán số tiền giảm
     */
    public Double calculateDiscount(Coupon coupon, Double originalAmount) {
        if (coupon == null || !coupon.isValid()) {
            return 0.0;
        }
        
        if (coupon.getDiscountType() == Coupon.DiscountType.PERCENTAGE) {
            return originalAmount * (coupon.getDiscountValue() / 100.0);
        } else {
            // Giảm theo tiền cố định, không vượt quá số tiền ban đầu
            return Math.min(coupon.getDiscountValue(), originalAmount);
        }
    }
    
    /**
     * Sinh mã unique
     */
    private String generateUniqueCode() {
        String code;
        do {
            code = "CP" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (couponRepository.existsByCode(code));
        return code;
    }
}
