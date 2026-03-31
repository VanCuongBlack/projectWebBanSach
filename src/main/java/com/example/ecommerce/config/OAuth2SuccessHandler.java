package com.example.ecommerce.config;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.service.CoinService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CoinService coinService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                       Authentication authentication) throws IOException, ServletException {
        DefaultOAuth2User oAuth2User = (DefaultOAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");

        if (email != null) {
            Optional<User> userOptional = Optional.ofNullable(userRepository.findByUsername(email));

            if (userOptional.isEmpty()) {
                // Tạo user mới từ Google OAuth
                User newUser = new User();
                newUser.setUsername(email);
                newUser.setPassword(""); // Google OAuth user không có password
                newUser.setRole("ROLE_USER");
                newUser.setCoins(0L); // Khởi tạo coin = 0
                User savedUser = userRepository.save(newUser);

                // Tạo cart cho user mới
                Cart cart = new Cart();
                cart.setUser(savedUser);
                cartRepository.save(cart);
            } else {
                // User đã tồn tại, thêm coin hàng ngày
                User existingUser = userOptional.get();
                coinService.addDailyLoginCoins(existingUser);
            }
        }

        setDefaultTargetUrl("/");
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
