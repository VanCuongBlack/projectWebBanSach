package com.example.ecommerce.service;

import com.example.ecommerce.entity.*;
import com.example.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CoinService {
    private static final Logger logger = LoggerFactory.getLogger(CoinService.class);
    
    private final CoinTransactionRepository coinTransactionRepository;
    private final CoinExchangeRepository coinExchangeRepository;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    
    // Hằng số
    private static final Long DAILY_LOGIN_COINS = 10L; // 10 coin mỗi lần đăng nhập
    private static final Long COINS_PER_PERCENT = 5L; // 5 coin cho 1% giảm giá
    
    /**
     * Tăng coin cho user khi đăng nhập (tối đa 1 lần/ngày)
     * Sử dụng pessimistic locking để tránh race condition
     */
    public void addDailyLoginCoins(User user) {
        // Kiểm tra xem user đã nhận coin hôm nay chưa
        if (coinTransactionRepository.countDailyLoginToday(user) == 0) {
            // Lấy user với lock để tránh concurrent updates
            User lockedUser = userRepository.findByIdForUpdate(user.getId());
            
            lockedUser.setCoins(lockedUser.getCoins() + DAILY_LOGIN_COINS);
            userRepository.save(lockedUser);
            
            // Ghi lại transaction
            CoinTransaction transaction = CoinTransaction.builder()
                    .user(lockedUser)
                    .amount(DAILY_LOGIN_COINS)
                    .transactionType(CoinTransaction.TransactionType.DAILY_LOGIN)
                    .description("Nhận coin từ đăng nhập hàng ngày")
                    .build();
            coinTransactionRepository.save(transaction);
        }
    }
    
    /**
     * Lấy danh sách các mức giảm giá có sẵn (5%, 10%, 15%, 20%, 25%)
     * và số coin cần để đổi lấy mỗi mức
     */
    public List<CoinExchangeOption> getExchangeOptions() {
        List<CoinExchangeOption> options = new ArrayList<>();
        
        // Tạo các tùy chọn từ 5% đến 25%
        for (int discount = 5; discount <= 25; discount += 5) {
            Long coinsNeeded = (long) (discount * COINS_PER_PERCENT);
            options.add(new CoinExchangeOption(discount, coinsNeeded));
        }
        
        return options;
    }
    
    /**
     * Trao đổi coin lấy mã giảm giá
     */
    public Coupon exchangeCoinsForCoupon(User user, int discountPercentage) throws Exception {
        logger.info("User {} attempting to exchange coins for {}% discount coupon", user.getId(), discountPercentage);
        
        // Validate discount percentage (phải từ 5 đến 25)
        if (discountPercentage < 5 || discountPercentage > 25 || discountPercentage % 5 != 0) {
            logger.warn("Invalid discount percentage: {}", discountPercentage);
            throw new Exception("Mức giảm giá không hợp lệ! Phải từ 5% đến 25% (bước 5%)");
        }
        
        // Tính coin cần để đổi
        Long coinsNeeded = (long) (discountPercentage * COINS_PER_PERCENT);
        
        // Kiểm tra xem user có đủ coin không
        if (user.getCoins() < coinsNeeded) {
            logger.warn("User {} insufficient coins. Need: {}, Have: {}", user.getId(), coinsNeeded, user.getCoins());
            throw new Exception("Bạn không có đủ coin! Cần " + coinsNeeded + 
                              " coin nhưng chỉ có " + user.getCoins() + " coin");
        }
        
        // Tạo mã giảm giá mới
        String code = generateUniqueCode();
        Coupon coupon = Coupon.builder()
                .code(code)
                .user(user)
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue((double) discountPercentage)
                .isUsed(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(30)) // Hết hạn sau 30 ngày
                .build();
        coupon = couponRepository.save(coupon);
        
        // Trừ coin từ user
        user.setCoins(user.getCoins() - coinsNeeded);
        userRepository.save(user);
        
        // Ghi lại transaction sử dụng coin
        CoinTransaction transaction = CoinTransaction.builder()
                .user(user)
                .amount(-coinsNeeded) // Âm = sử dụng
                .transactionType(CoinTransaction.TransactionType.EXCHANGE)
                .description("Đổi " + coinsNeeded + " coin lấy coupon giảm " + discountPercentage + "%")
                .build();
        coinTransactionRepository.save(transaction);
        
        // Ghi lại exchange
        CoinExchange exchange = CoinExchange.builder()
                .user(user)
                .coupon(coupon)
                .coinsSpent(coinsNeeded)
                .discountPercentage((double) discountPercentage)
                .build();
        coinExchangeRepository.save(exchange);
        
        return coupon;
    }
    
    /**
     * Lấy lịch sử transaction của user
     */
    public List<CoinTransaction> getUserTransactionHistory(User user) {
        return coinTransactionRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    /**
     * Lấy lịch sử trao đổi của user
     */
    public List<CoinExchange> getUserExchangeHistory(User user) {
        return coinExchangeRepository.findByUserOrderByExchangedAtDesc(user);
    }
    
    /**
     * Tạo mã giảm giá duy nhất
     */
    private String generateUniqueCode() {
        String code;
        do {
            code = "COIN" + System.currentTimeMillis() % 1000000;
        } while (couponRepository.existsByCode(code));
        return code;
    }
    
    /**
     * DTO cho các tùy chọn trao đổi
     */
    public static class CoinExchangeOption {
        public int discountPercentage;
        public Long coinsNeeded;
        
        public CoinExchangeOption(int discountPercentage, Long coinsNeeded) {
            this.discountPercentage = discountPercentage;
            this.coinsNeeded = coinsNeeded;
        }
    }
}
