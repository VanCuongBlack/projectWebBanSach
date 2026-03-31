package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.entity.Review;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.service.ProductService;
import com.example.ecommerce.service.UserService;
import com.example.ecommerce.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/product")
public class ProductController {
    private final ProductService productService;
    private final CartService cartService;
    private final UserService userService;
    private final ReviewService reviewService;

    @GetMapping("/{id}")
    public String viewProduct(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return "redirect:/";
        }
        
        // Lấy danh sách review
        List<Review> reviews = reviewService.getReviewsByProduct(id);
        ReviewService.ReviewStats stats = reviewService.getReviewStats(id);
        
        // Kiểm tra xem user đã review sản phẩm này chưa
        boolean hasReviewed = false;
        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            hasReviewed = reviewService.hasUserReviewedProduct(id, user);
        }
        
        model.addAttribute("product", product);
        model.addAttribute("reviews", reviews);
        model.addAttribute("reviewStats", stats);
        model.addAttribute("hasReviewed", hasReviewed);
        return "product/detail";
    }

    @PostMapping("/{id}/add-to-cart")
    public String addToCart(@PathVariable Long id,
                            @RequestParam(defaultValue = "1") int quantity,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        cartService.addToCart(user, id, quantity);
        redirectAttributes.addFlashAttribute("success", "Thêm vào giỏ hàng thành công!");
        return "redirect:/product/" + id;
    }

    @PostMapping("/{id}/buy-now")
    public String buyNow(@PathVariable Long id,
                         @RequestParam(defaultValue = "1") int quantity,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        // Add to cart temporarily
        cartService.addToCart(user, id, quantity);
        // Redirect to checkout
        return "redirect:/order/checkout";
    }

    /**
     * Thêm hoặc cập nhật review cho một sản phẩm
     */
    @PostMapping("/{id}/review")
    public String submitReview(@PathVariable Long id,
                              @RequestParam Integer rating,
                              @RequestParam String comment,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        reviewService.createOrUpdateReview(id, user, rating, comment);
        
        redirectAttributes.addFlashAttribute("success", "Đánh giá đã được gửi thành công!");
        return "redirect:/product/" + id;
    }

    /**
     * Xóa review (chỉ tác giả hoặc admin)
     */
    @PostMapping("/review/{reviewId}/delete")
    public String deleteReview(@PathVariable Long reviewId,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        Review review = reviewService.getReviewById(reviewId);
        if (review == null) {
            return "redirect:/";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        
        // Kiểm tra xem user có phải là tác giả của review hoặc admin không
        if (!review.getUser().getId().equals(user.getId()) && !user.getRole().equals("ADMIN")) {
            redirectAttributes.addFlashAttribute("error", "Bạn không có quyền xóa đánh giá này!");
            return "redirect:/product/" + review.getProduct().getId();
        }

        Long productId = review.getProduct().getId();
        reviewService.deleteReview(reviewId, productId);
        redirectAttributes.addFlashAttribute("success", "Đánh giá đã được xóa thành công!");
        return "redirect:/product/" + productId;
    }
}

