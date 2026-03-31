
package com.example.ecommerce.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;
import com.example.ecommerce.service.ProductService;
import java.util.List;
import java.util.stream.Collectors;

@Controller @RequiredArgsConstructor
public class HomeController {
 private final ProductService productService;
 private static final int PAGE_SIZE = 12; // Items per page

 @GetMapping("/")
 public String home(
     @RequestParam(value = "search", required = false) String search,
     @RequestParam(value = "category", required = false) String category,
     @RequestParam(value = "sort", defaultValue = "default") String sort,
     @RequestParam(value = "page", defaultValue = "1") int page,
     Model model){
   
   // Validate page number
   if (page < 1) page = 1;
   
   // Xử lý tìm kiếm và lọc
   List<com.example.ecommerce.entity.Product> products;
   
   // Kiểm tra xem có tìm kiếm hoặc lọc không
   boolean hasSearch = search != null && !search.trim().isEmpty();
   boolean hasCategory = category != null && !category.trim().isEmpty();
   
   if (hasSearch || hasCategory) {
    
    String searchParam = hasSearch ? search.trim() : null;
    String categoryParam = hasCategory ? category.trim() : null;

    products = productService.searchByNameAndCategory(searchParam, categoryParam, sort);
   } else {
     // Nếu không có tìm kiếm, chỉ lấy theo sắp xếp
     if ("price_asc".equals(sort)) {
       products = productService.searchByNameSortByPriceAsc(null);
     } else if ("price_desc".equals(sort)) {
       products = productService.searchByNameSortByPriceDesc(null);
     } else if ("bestseller".equals(sort)) {
       products = productService.getBestsellingProducts();
     } else {
       products = productService.getAllProducts();
     }
   }
   
   // Apply pagination
   int totalProducts = products.size();
   int totalPages = (int) Math.ceil((double) totalProducts / PAGE_SIZE);
   if (page > totalPages && totalPages > 0) page = totalPages;
   
   int startIndex = (page - 1) * PAGE_SIZE;
   int endIndex = Math.min(startIndex + PAGE_SIZE, totalProducts);
   List<com.example.ecommerce.entity.Product> paginatedProducts = 
       startIndex < totalProducts ? products.subList(startIndex, endIndex) : List.of();
   
   // Thêm dữ liệu vào model
   model.addAttribute("products", paginatedProducts);
   model.addAttribute("currentPage", page);
   model.addAttribute("totalPages", totalPages);
   model.addAttribute("pageSize", PAGE_SIZE);
   model.addAttribute("totalProducts", totalProducts);
   model.addAttribute("categories", productService.getAllCategories());
   model.addAttribute("bestsellers", productService.getBestsellingProducts());
   model.addAttribute("search", search);
   model.addAttribute("selectedCategory", category);
   model.addAttribute("selectedSort", sort);
   
   return "index";
 }

 @GetMapping("/bestsellers")
 public String bestsellers(Model model) {
   // Lấy top 5 sách bán chạy trong tuần
   model.addAttribute("bestsellers", productService.getBestsellingProducts()
     .stream()
     .limit(5)
     .collect(java.util.stream.Collectors.toList()));
   model.addAttribute("categories", productService.getAllCategories());
   return "bestsellers";
 }

 @GetMapping("/login")
 public String login(){ return "login"; }

 @GetMapping("/register")
 public String register(@RequestParam(value = "otp", required = false) String otp,
                        @ModelAttribute("email") String email,
                        Model model) {
     model.addAttribute("otp", otp);
     model.addAttribute("email", email);
     return "register";
 }
}

