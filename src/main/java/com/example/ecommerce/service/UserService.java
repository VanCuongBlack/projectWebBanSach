package com.example.ecommerce.service;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final CouponService couponService;
    private final NotificationService notificationService;
    private final CoinService coinService;

    public User registerUser(String username, String password) throws Exception {
        // Check if user already exists
        if (userRepository.findByUsername(username) != null) {
            throw new Exception("Username already exists!");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_USER");
        user.setCoins(0L); // Khởi tạo coin = 0

        User savedUser = userRepository.save(user);

        // Create a cart for the new user
        Cart cart = new Cart();
        cart.setUser(savedUser);
        cartRepository.save(cart);
        
        // Tặng mã giảm 20% cho user mới
        com.example.ecommerce.entity.Coupon welcomeCoupon = couponService.createWelcomeCoupon(savedUser);
        
        // Tạo thông báo về mã giảm giá
        notificationService.createCouponNotification(
                savedUser, 
                welcomeCoupon.getCode(), 
                "20% cho đơn hàng đầu tiên"
        );

        return savedUser;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }
    
    /**
     * Thêm coin hàng ngày khi đăng nhập (tối đa 1 lần/ngày)
     */
    public void grantDailyLoginCoins(User user) {
        coinService.addDailyLoginCoins(user);
    }
}
