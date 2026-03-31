
package com.example.ecommerce.entity;
import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @NotBlank @Column(unique=true, nullable = false)
 private String username;

 @Email @Column(unique = true, nullable = false)
 private String email;

 @NotBlank
 @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$",
          message = "Mật khẩu phải từ 8 ký tự, bao gồm chữ hoa, chữ thường, và ký tự đặc biệt")
 private String password;

 @Column(nullable = false)
 private String role; // ROLE_USER, ROLE_ADMIN

 @Column(nullable = false)
 @Builder.Default
 private Long coins = 0L; // Số coin hiện có
 
 @Column(name = "phone")
 @Pattern(regexp = "^[0-9\\-\\+]{10,15}$", message = "Số điện thoại không hợp lệ")
 private String phone;

 @Column(name = "full_name")
 @Size(min = 2, max = 100)
 private String fullName;

 @Column(name = "address")
 @Size(max = 500)
 private String address;

 @Column(name = "created_at", updatable = false)
 private LocalDateTime createdAt;

 @Column(name = "updated_at")
 private LocalDateTime updatedAt;

 @PrePersist
 protected void onCreate() {
     createdAt = LocalDateTime.now();
     updatedAt = LocalDateTime.now();
 }

 @PreUpdate
 protected void onUpdate() {
     updatedAt = LocalDateTime.now();
 }
}
