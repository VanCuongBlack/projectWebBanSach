package com.example.ecommerce.service;

import com.example.ecommerce.entity.OTP;
import com.example.ecommerce.repository.OTPRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class OTPService {
    private final OTPRepository otpRepository;
    private final EmailService emailService;

    public void generateAndSendOtp(String email, String username, String password) {
        // Tạo mã OTP 6 chữ số
        String otp = String.format("%06d", new Random().nextInt(1000000));

        // Kiểm tra OTP cũ
        var otpOptional = otpRepository.findByEmail(email);
        OTP otpEntity;

        if (otpOptional.isPresent()) {
            // Update OTP cũ
            otpEntity = otpOptional.get();
            otpEntity.setCode(otp);
            otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(10));
            otpEntity.setUsername(username);
            otpEntity.setPassword(password);
            otpEntity.setVerified(false);
        } else {
            // Tạo OTP mới
            otpEntity = new OTP();
            otpEntity.setEmail(email);
            otpEntity.setCode(otp);
            otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(10));
            otpEntity.setUsername(username);
            otpEntity.setPassword(password);
            otpEntity.setVerified(false);
        }

        otpRepository.save(otpEntity);

        // Gửi OTP qua email
        emailService.sendOtpEmail(email, otp);
    }

    public boolean verifyOtp(String email, String code) {
        var otpOptional = otpRepository.findByEmail(email);
        if (otpOptional.isEmpty()) {
            return false;
        }

        OTP otp = otpOptional.get();
        if (otp.isExpired()) {
            otpRepository.delete(otp);
            return false;
        }

        if (!otp.getCode().equals(code)) {
            return false;
        }

        otp.setVerified(true);
        otpRepository.save(otp);
        return true;
    }

    public OTP getOtpByEmail(String email) {
        return otpRepository.findByEmail(email).orElse(null);
    }

    public void deleteOtp(String email) {
        otpRepository.deleteByEmail(email);
    }
}
