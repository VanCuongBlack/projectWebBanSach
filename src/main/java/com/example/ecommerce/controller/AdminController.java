package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.service.ProductService;
import com.example.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;
    private final com.example.ecommerce.service.ImageService imageService;
    private final com.example.ecommerce.service.CouponService couponService;
    private final com.example.ecommerce.service.NotificationService notificationService;
    private final com.example.ecommerce.repository.UserRepository userRepository;

    @GetMapping("/products")
    public String adminProducts(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";

        model.addAttribute("products", productService.getAllProducts());
        return "admin/products";
    }

    @GetMapping("/product/new")
    public String newProduct(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";

        model.addAttribute("product", new Product());
        model.addAttribute("categories", productService.getAllCategories());
        try {
            model.addAttribute("availableImages", imageService.listImages());
        } catch (Exception e) {
            model.addAttribute("availableImages", java.util.Collections.emptyList());
        }
        return "admin/product-form";
    }

    @PostMapping("/product")
    public String saveProduct(@AuthenticationPrincipal UserDetails userDetails,
                              @Valid @ModelAttribute Product product,
                              BindingResult bindingResult,
                              @RequestParam(value = "imageFile", required = false) org.springframework.web.multipart.MultipartFile imageFile,
                              @RequestParam(value = "imageSelect", required = false) String imageSelect,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";
        if (bindingResult.hasErrors()) {
            model.addAttribute("product", product);
            model.addAttribute("categories", productService.getAllCategories());
            try { model.addAttribute("availableImages", imageService.listImages()); } catch (Exception e){ model.addAttribute("availableImages", java.util.Collections.emptyList()); }
            return "admin/product-form";
        }

        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                String path = imageService.save(imageFile);
                product.setImageUrl(path);
            } else if (imageSelect != null && !imageSelect.isBlank()) {
                product.setImageUrl(imageSelect);
            }
        } catch (Exception e) {
            // ignore image save errors for now
        }

        productService.createProduct(product);
        redirectAttributes.addFlashAttribute("success", "Sản phẩm đã được tạo thành công!");
        return "redirect:/admin/products";
    }

    @GetMapping("/product/{id}/edit")
    public String editProduct(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";

        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", productService.getAllCategories());
        try { model.addAttribute("availableImages", imageService.listImages()); } catch (Exception e){ model.addAttribute("availableImages", java.util.Collections.emptyList()); }
        return "admin/product-form";
    }

    @PostMapping("/product/{id}")
    public String updateProduct(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                @Valid @ModelAttribute Product productDetails,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes,
                                @RequestParam(value = "imageFile", required = false) org.springframework.web.multipart.MultipartFile imageFile,
                                @RequestParam(value = "imageSelect", required = false) String imageSelect) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";
        if (bindingResult.hasErrors()) {
            Product existing = productService.getProductById(id);
            // keep id in form
            productDetails.setId(id);
            model.addAttribute("product", productDetails);
            model.addAttribute("categories", productService.getAllCategories());
            try { model.addAttribute("availableImages", imageService.listImages()); } catch (Exception e){ model.addAttribute("availableImages", java.util.Collections.emptyList()); }
            return "admin/product-form";
        }

        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                String path = imageService.save(imageFile);
                productDetails.setImageUrl(path);
            } else if (imageSelect != null && !imageSelect.isBlank()) {
                productDetails.setImageUrl(imageSelect);
            }
        } catch (Exception e) {
            // ignore
        }

        productService.updateProduct(id, productDetails);
        redirectAttributes.addFlashAttribute("success", "Sản phẩm đã được cập nhật thành công!");
        return "redirect:/admin/products";
    }

    @PostMapping("/product/{id}/delete")
    public String deleteProduct(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";

        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Sản phẩm đã được xóa thành công!");
        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String adminOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";

        return "admin/orders";
    }

    @GetMapping("/coupons")
    public String adminCoupons(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";

        return "admin/coupons";
    }

    /**
     * Phát mã giảm giá ngẫu nhiên cho tất cả user
     */
    @PostMapping("/coupons/distribute-random")
    public String distributeRandomCoupons(
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        if (userDetails == null) return "redirect:/login";
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null || !user.getRole().equals("ROLE_ADMIN")) return "redirect:/login";

        try {
            java.util.List<User> allUsers = userRepository.findAll();
            java.util.List<com.example.ecommerce.entity.Coupon> coupons = couponService.distributeRandomCoupons(allUsers);

            // Gửi thông báo cho từng user
            for (int i = 0; i < allUsers.size(); i++) {
                com.example.ecommerce.entity.Coupon coupon = coupons.get(i);
                String discount = coupon.getDiscountType().equals(com.example.ecommerce.entity.Coupon.DiscountType.PERCENTAGE)
                        ? coupon.getDiscountValue() + "%"
                        : "Giảm " + String.format("%.0f", coupon.getDiscountValue()) + "k";
                notificationService.createCouponNotification(allUsers.get(i), coupon.getCode(), discount);
            }

            redirectAttributes.addFlashAttribute("message", "✅ Phát tặng " + coupons.size() + " mã giảm giá thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi: " + e.getMessage());
        }

        return "redirect:/admin/coupons";
    }
}
