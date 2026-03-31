package com.example.ecommerce.repository;

import com.example.ecommerce.entity.CoinExchange;
import com.example.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoinExchangeRepository extends JpaRepository<CoinExchange, Long> {
    
    List<CoinExchange> findByUserOrderByExchangedAtDesc(User user);
}
