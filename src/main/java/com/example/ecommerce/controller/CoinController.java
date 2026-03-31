package com.example.ecommerce.controller;

import com.example.ecommerce.entity.CoinExchange;
import com.example.ecommerce.entity.CoinTransaction;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.CoinService;
import com.example.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/coins")
@RequiredArgsConstructor
public class CoinController {
    
    private final CoinService coinService;
    private final UserService userService;
    
    /**
     * Hiển thị trang quản lý coin - gồm lịch sử, tùy chọn trao đổi
     */
    @GetMapping
    public String showCoinsPage(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName());
        
        // Lấy lịch sử transaction
        List<CoinTransaction> transactions = coinService.getUserTransactionHistory(user);
        
        // Lấy lịch sử trao đổi
        List<CoinExchange> exchanges = coinService.getUserExchangeHistory(user);
        
        // Lấy các tùy chọn trao đổi
        List<CoinService.CoinExchangeOption> exchangeOptions = coinService.getExchangeOptions();
        
        model.addAttribute("user", user);
        model.addAttribute("transactions", transactions);
        model.addAttribute("exchanges", exchanges);
        model.addAttribute("exchangeOptions", exchangeOptions);
        
        return "coins/coins-dashboard";
    }
    
    /**
     * Trao đổi coin lấy mã giảm giá
     */
    @PostMapping("/exchange")
    public String exchangeCoins(
            Authentication authentication,
            @RequestParam int discountPercentage,
            RedirectAttributes redirectAttributes) {
        
        try {
            User user = userService.findByUsername(authentication.getName());
            
            // Trao đổi coin
            var coupon = coinService.exchangeCoinsForCoupon(user, discountPercentage);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Trao đổi thành công! Mã giảm giá: " + coupon.getCode());
            redirectAttributes.addFlashAttribute("couponCode", coupon.getCode());
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/coins";
    }
    
    /**
     * Lấy thông tin coin của user (API endpoint)
     */
    @GetMapping("/api/balance")
    @ResponseBody
    public CoinBalanceResponse getCoinBalance(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        return new CoinBalanceResponse(user.getCoins());
    }
    
    /**
     * DTO cho response coin balance
     */
    public static class CoinBalanceResponse {
        public Long coins;
        
        public CoinBalanceResponse(Long coins) {
            this.coins = coins;
        }
    }
}
