package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.OTP;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.service.OTPService;
import com.example.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final OTPService otpService;
    private final CartRepository cartRepository;

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password,
                               @RequestParam String confirmPassword,
                               RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match!");
            return "redirect:/register";
        }

        try {
            userService.registerUser(username, password);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @PostMapping("/register/send-otp")
    public String sendOtp(@RequestParam String email,
                         @RequestParam String username,
                         @RequestParam String password,
                         @RequestParam String confirmPassword,
                         RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu không khớp!");
            return "redirect:/register";
        }

        // Validate password format
        if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$")) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu phải từ 8 ký tự, bao gồm chữ hoa, chữ thường, và ký tự đặc biệt");
            return "redirect:/register";
        }

        try {
            // Kiểm tra xem email đã tồn tại chưa
            User existingUser = userService.findByUsername(email);
            if (existingUser != null) {
                redirectAttributes.addFlashAttribute("error", "Email đã được đăng ký!");
                return "redirect:/register";
            }

            // Gửi OTP
            otpService.generateAndSendOtp(email, username, password);
            redirectAttributes.addFlashAttribute("success", "Mã OTP đã được gửi đến email của bạn!");
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/register?otp=true";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/register";
        }
    }

    @PostMapping("/register/verify-otp")
    public String verifyOtp(@RequestParam String email,
                           @RequestParam String otp,
                           RedirectAttributes redirectAttributes) {
        try {
            if (!otpService.verifyOtp(email, otp)) {
                redirectAttributes.addFlashAttribute("error", "Mã OTP không hợp lệ hoặc đã hết hạn!");
                redirectAttributes.addFlashAttribute("email", email);
                return "redirect:/register?otp=true";
            }

            // Lấy thông tin từ OTP
            OTP otpEntity = otpService.getOtpByEmail(email);
            if (otpEntity == null) {
                redirectAttributes.addFlashAttribute("error", "Lỗi xác thực OTP!");
                return "redirect:/register";
            }

            // Tạo user mới
            User newUser = new User();
            newUser.setUsername(email);
            newUser.setPassword(userService.encodePassword(otpEntity.getPassword()));
            newUser.setRole("ROLE_USER");
            userService.saveUser(newUser);

            // Tạo cart cho user
            Cart cart = new Cart();
            cart.setUser(newUser);
            cartRepository.save(cart);

            // Xóa OTP
            otpService.deleteOtp(email);

            redirectAttributes.addFlashAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        return "user/profile";
    }
}
