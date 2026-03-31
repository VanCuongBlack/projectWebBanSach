
package com.example.ecommerce.entity;
import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Entity @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @NotBlank
 private String name;

 @NotNull @Positive
 private Double price;

 @NotNull @PositiveOrZero
 private Integer quantity;

 @Lob
 @Column(columnDefinition = "TEXT")
 private String description;

 @Size(max=500)
 private String imageUrl; // URL hoặc đường dẫn ảnh

 @Min(0) @Max(5)
 @Builder.Default
 private Double rating = 0.0; // Đánh giá trung bình từ các review

 @PositiveOrZero
 @Builder.Default
 private Integer salesCount = 0; // Số lượng bán được (theo dõi sách bán chạy)

 @Size(max=100)
 private String category; // Danh mục sách

 @Column(name = "created_at", updatable = false)
 private LocalDateTime createdAt;

 @Column(name = "updated_at")
 private LocalDateTime updatedAt;

 // Quan hệ một-nhiều với Review
 @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
 @Builder.Default
 private List<Review> reviews = new ArrayList<>(); // Danh sách các đánh giá/bình luận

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
