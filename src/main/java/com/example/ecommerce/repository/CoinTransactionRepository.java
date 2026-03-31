package com.example.ecommerce.repository;

import com.example.ecommerce.entity.CoinTransaction;
import com.example.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoinTransactionRepository extends JpaRepository<CoinTransaction, Long> {
    
    List<CoinTransaction> findByUserOrderByCreatedAtDesc(User user);
    
    // Kiểm tra xem user đã nhận coin hôm nay chưa
    @Query("SELECT COUNT(t) FROM CoinTransaction t WHERE t.user = :user " +
           "AND t.transactionType = 'DAILY_LOGIN' " +
           "AND CAST(t.createdAt AS DATE) = CAST(CURRENT_TIMESTAMP AS DATE)")
    long countDailyLoginToday(User user);
}
