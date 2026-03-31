package com.example.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "coin_exchange")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoinExchange {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", nullable = false)
    private Coupon coupon; // Mã giảm giá được trao đổi
    
    @Column(nullable = false)
    private Long coinsSpent; // Số coin đã sử dụng để đổi
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime exchangedAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private Double discountPercentage; // Giá trị giảm giá (5% - 25%)
}
