package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Notification;
import com.example.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    /**
     * Lấy tất cả thông báo của một người dùng
     */
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * Lấy thông báo chưa đọc của người dùng
     */
    List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user);
    
    /**
     * Đếm số thông báo chưa đọc
     */
    long countByUserAndIsReadFalse(User user);
    
    /**
     * Đánh dấu thông báo đã đọc
     */
    @Transactional
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id")
    void markAsRead(@Param("id") Long id);
    
    /**
     * Đánh dấu tất cả thông báo của user đã đọc
     */
    @Transactional
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user = :user")
    void markAllAsRead(@Param("user") User user);
    
    /**
     * Xóa thông báo cũ hơn thời điểm cutoff
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.user = :user AND n.createdAt < :cutoff")
    void deleteOldNotifications(@Param("user") User user, @Param("cutoff") java.time.LocalDateTime cutoff);
}
