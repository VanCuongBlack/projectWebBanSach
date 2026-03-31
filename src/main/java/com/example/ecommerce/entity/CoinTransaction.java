package com.example.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "coin_transaction")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoinTransaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private Long amount; // Số coin thay đổi (dương = nhận, âm = sử dụng)
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType; // DAILY_LOGIN, EXCHANGE
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(length = 500)
    private String description; // Mô tả chi tiết (ví dụ: "Đổi lấy coupon 15%")
    
    public enum TransactionType {
        DAILY_LOGIN,    // Nhận coin từ đăng nhập hàng ngày
        EXCHANGE        // Sử dụng coin để đổi coupon
    }
}
