package com.example.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupon")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String code;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiscountType discountType; // PERCENTAGE hoặc FIXED_AMOUNT
    
    @Column(nullable = false)
    private Double discountValue; // Giá trị giảm (%)  hoặc tiền (VND)
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // Người được tặng mã
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isUsed = false; // Đã sử dụng hay chưa
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime expiresAt; // Ngày hết hạn (nullable => null = không hết hạn)
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    public enum DiscountType {
        PERCENTAGE,      // Giảm theo %
        FIXED_AMOUNT     // Giảm theo tiền cố định
    }
    
    /**
     * Kiểm tra mã giảm giá còn hiệu lực không
     */
    public boolean isValid() {
        if (isUsed) return false;
        if (expiresAt == null) return true; // null nghĩa là không có hạn sử dụng
        return LocalDateTime.now().isBefore(expiresAt);
    }
}
