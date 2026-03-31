package com.example.ecommerce.config;

import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticationSuccessListener {
    
    private final UserService userService;
    
    /**
     * Lắng nghe sự kiện đăng nhập thành công và thêm coin hàng ngày
     */
    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        Authentication authentication = event.getAuthentication();
        String username = authentication.getName();
        
        // Tìm user và thêm coin hàng ngày
        User user = userService.findByUsername(username);
        if (user != null) {
            userService.grantDailyLoginCoins(user);
        }
    }
}
