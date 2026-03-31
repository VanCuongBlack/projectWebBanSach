
package com.example.ecommerce.init;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import com.example.ecommerce.repository.*;
import com.example.ecommerce.entity.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
@RequiredArgsConstructor
public class DataInitializer {
 private final UserRepository userRepo;
 private final ProductRepository productRepo;
 private final CartRepository cartRepo;
 private final PasswordEncoder encoder;
 private final com.example.ecommerce.service.ProductService productService;
 private final com.example.ecommerce.service.CouponService couponService;
 private final com.example.ecommerce.service.NotificationService notificationService;

 @PostConstruct
 public void init(){
  if(userRepo.count()==0){
    User admin=new User();
    admin.setUsername("admin");
    admin.setPassword(encoder.encode("123456"));
    admin.setRole("ROLE_ADMIN");
    User savedAdmin = userRepo.save(admin);
    
    // Create cart for admin
    Cart adminCart = new Cart();
    adminCart.setUser(savedAdmin);
    cartRepo.save(adminCart);
  }
  // grant welcome coupons to all existing non-admin users if they don't already have one
  userRepo.findAll().forEach(u -> {
      if (u.getRole() != null && u.getRole().equals("ROLE_USER")) {
          // check if user already has a coupon
          java.util.List<com.example.ecommerce.entity.Coupon> existing = couponService.getUserCoupons(u);
          if (existing.isEmpty()) {
              com.example.ecommerce.entity.Coupon c = couponService.createWelcomeCoupon(u);
              notificationService.createCouponNotification(u, c.getCode(), "20% cho đơn hàng đầu tiên");
          }
      }
  });
  if(productRepo.count()==0){
    // populate some example categories and products
    String[] cats = {"Tiểu thuyết","Kinh tế","Kỹ năng","Lịch sử","Thiếu nhi"};
    for(int i=1;i<=5;i++){
      Product p=new Product();
      p.setName("Book " + i);
      p.setPrice(15.99 + (i * 2.5));
      p.setQuantity(50);
      p.setDescription("A great book - Title #" + i);
      // assign category in round-robin
      p.setCategory(cats[(i-1) % cats.length]);
      productRepo.save(p);
    }
  } else {
    // clean up existing categories by trimming whitespace
    productRepo.findAll().forEach(prod -> {
        if (prod.getCategory() != null) {
            // use service helper to normalize trimming and comma removal
            String normalized = productService.normalizeCategory(prod.getCategory());
            // also enforce casing consistency
            if (!normalized.isEmpty()) {
                normalized = normalized.substring(0,1).toUpperCase()
                    + normalized.substring(1).toLowerCase();
            }
            if (!normalized.equals(prod.getCategory())) {
                prod.setCategory(normalized);
                productRepo.save(prod);
            }
        }
    });

    // if there are products but none have categories, insert one product per category
    java.util.List<String> existingCats = productRepo.findAll()
        .stream()
        .map(Product::getCategory)
        .filter(c -> c != null && !c.isEmpty())
        .distinct()
        .toList();
    if(existingCats.isEmpty()){
      String[] cats = {"Tiểu thuyết","Kinh tế","Kỹ năng","Lịch sử","Thiếu nhi"};
      for(String cat : cats){
        Product p = new Product();
        p.setName(cat + " Sample");
        p.setPrice(9.99);
        p.setQuantity(10);
        p.setDescription("Mẫu cho danh mục " + cat);
        p.setCategory(cat);
        productRepo.save(p);
      }
    }
  }
 }

}
