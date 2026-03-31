package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Notification;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.NotificationService;
import com.example.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    private final UserService userService;
    
    /**
     * Hiển thị danh sách thông báo
     */
    @GetMapping
    public String viewNotifications(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        List<Notification> notifications = notificationService.getUserNotifications(user);
        long unreadCount = notificationService.getUnreadCount(user);
        
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", unreadCount);
        
        // Đánh dấu tất cả đã đọc
        notificationService.markAllAsRead(user);
        
        return "notification/list";
    }
    
    /**
     * Lấy danh sách thông báo chưa đọc (API)
     */
    @GetMapping("/api/unread")
    @ResponseBody
    public Map<String, Object> getUnreadNotifications(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return new HashMap<>();
        }
        
        User user = userService.findByUsername(authentication.getName());
        List<Notification> unreadNotifications = notificationService.getUnreadNotifications(user);
        long unreadCount = unreadNotifications.size();
        
        Map<String, Object> response = new HashMap<>();
        response.put("count", unreadCount);
        response.put("notifications", unreadNotifications);
        
        return response;
    }
    
    /**
     * Lấy số thông báo chưa đọc (API)
     */
    @GetMapping("/api/unread-count")
    @ResponseBody
    public Map<String, Long> getUnreadCount(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return new HashMap<>();
        }
        
        User user = userService.findByUsername(authentication.getName());
        long count = notificationService.getUnreadCount(user);
        
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return response;
    }
    
    /**
     * Đánh dấu thông báo đã đọc (API)
     */
    @PostMapping("/api/{id}/read")
    @ResponseBody
    public Map<String, String> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        return response;
    }
    
    /**
     * Xóa thông báo (API)
     */
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public Map<String, String> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        return response;
    }
}
