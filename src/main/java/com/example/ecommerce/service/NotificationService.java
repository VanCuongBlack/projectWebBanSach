package com.example.ecommerce.service;

import com.example.ecommerce.entity.Notification;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    /**
     * Tạo thông báo mới
     */
    public Notification createNotification(User user, String message, Notification.NotificationType type, String actionUrl) {
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .type(type)
                .isRead(false)
                .actionUrl(actionUrl)
                .build();
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Tạo thông báo về coupon
     */
    public Notification createCouponNotification(User user, String couponCode, String discount) {
        String message = "🎉 Bạn được tặng mã giảm giá " + discount + " - Mã: " + couponCode;
        return createNotification(user, message, Notification.NotificationType.COUPON, "/coupons");
    }
    
    /**
     * Tạo thông báo chương trình khuyến mãi
     */
    public Notification createPromotionNotification(User user, String promoName, String description) {
        String message = "🔥 " + promoName + " - " + description;
        return createNotification(user, message, Notification.NotificationType.PROMOTION, "/promotions");
    }
    
    /**
     * Lấy tất cả thông báo của người dùng
     */
    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    /**
     * Lấy thông báo chưa đọc
     */
    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }
    
    /**
     * Đếm số thông báo chưa đọc
     */
    public long getUnreadCount(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }
    
    /**
     * Đánh dấu thông báo đã đọc
     */
    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }
    
    /**
     * Đánh dấu tất cả thông báo đã đọc
     */
    public void markAllAsRead(User user) {
        notificationRepository.markAllAsRead(user);
    }
    
    /**
     * Xóa thông báo
     */
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
    
    /**
     * Xóa thông báo cũ
     */
    public void deleteOldNotifications(User user) {
        java.time.LocalDateTime cutoff = java.time.LocalDateTime.now().minusDays(30);
        notificationRepository.deleteOldNotifications(user, cutoff);
    }
    
    /**
     * Lấy chi tiết thông báo
     */
    public Notification getNotification(Long id) {
        return notificationRepository.findById(id).orElse(null);
    }
}
