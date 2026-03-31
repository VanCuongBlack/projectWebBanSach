package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Coupon;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.CouponService;
import com.example.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {
    
    private final CouponService couponService;
    private final UserService userService;
    
    /**
     * Hiển thị danh sách coupon của user
     */
    @GetMapping
    public String viewCoupons(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        List<Coupon> allCoupons = couponService.getUserCoupons(user);
        List<Coupon> validCoupons = couponService.getValidCoupons(user);
        
        model.addAttribute("allCoupons", allCoupons);
        model.addAttribute("validCoupons", validCoupons);
        model.addAttribute("validCount", validCoupons.size());
        model.addAttribute("totalCount", allCoupons.size());
        
        return "coupon/list";
    }
    
    /**
     * Lấy chi tiết coupon theo ID (API)
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public Coupon getCoupon(@PathVariable Long id, Authentication authentication) {
        Coupon coupon = couponService.getCouponByCode(id.toString());
        return coupon;
    }
    
    /**
     * Kiểm tra coupon có hợp lệ (API)
     */
    @GetMapping("/api/check/{code}")
    @ResponseBody
    public java.util.Map<String, Object> checkCoupon(@PathVariable String code) {
        Coupon coupon = couponService.getCouponByCode(code);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        
        if (coupon != null && coupon.isValid()) {
            response.put("valid", true);
            response.put("discountType", coupon.getDiscountType());
            response.put("discountValue", coupon.getDiscountValue());
            response.put("message", "Mã hợp lệ!");
        } else {
            response.put("valid", false);
            response.put("message", "Mã không hợp lệ hoặc đã hết hạn!");
        }
        
        return response;
    }
}
