package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.service.QRCodeService;
import com.example.ecommerce.service.UserService;
import com.example.ecommerce.service.VNPayService;
import com.example.ecommerce.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;
    private final CartService cartService;
    private final QRCodeService qrCodeService;
    private final VNPayService vnPayService;
    private final CouponService couponService;

    // logger for debugging
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @GetMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(userDetails.getUsername());
        Cart cart = cartService.getCartByUser(user);
        Double totalAmount = cartService.calculateTotalAmount(user);
        
        model.addAttribute("cartItems", cart != null ? cart.getItems() : null);
        model.addAttribute("totalAmount", totalAmount);
        // provide placeholder for coupon code
        model.addAttribute("couponCode", "");
        model.addAttribute("discountAmount", 0);
        model.addAttribute("finalAmount", totalAmount);
        // Add valid coupons for the user so they can pick during checkout
        model.addAttribute("validCoupons", couponService.getValidCoupons(user));
        return "order/checkout";
    }

    @PostMapping("/create")
    public String createOrder(@AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam String fullName,
                              @RequestParam String email,
                              @RequestParam String phone,
                              @RequestParam String address,
                              @RequestParam(value = "couponCode", required = false) String couponCode,
                              @RequestParam(value = "paymentMethod", defaultValue = "COD") String paymentMethod,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        // Input validation
        if (fullName == null || fullName.trim().isEmpty() || fullName.length() > 100) {
            redirectAttributes.addFlashAttribute("error", "Tên không hợp lệ (2-100 ký tự)");
            return "redirect:/order/checkout";
        }

        if (email == null || email.trim().isEmpty() || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            redirectAttributes.addFlashAttribute("error", "Email không hợp lệ");
            return "redirect:/order/checkout";
        }

        if (phone == null || phone.trim().isEmpty() || !phone.matches("^[0-9\\-\\+]{10,15}$")) {
            redirectAttributes.addFlashAttribute("error", "Số điện thoại không hợp lệ (10-15 chữ số)");
            return "redirect:/order/checkout";
        }

        if (address == null || address.trim().isEmpty() || address.length() > 500) {
            redirectAttributes.addFlashAttribute("error", "Địa chỉ không hợp lệ (1-500 ký tự)");
            return "redirect:/order/checkout";
        }

        if (paymentMethod == null || (!paymentMethod.equals("COD") && !paymentMethod.equals("BANK_TRANSFER") && !paymentMethod.equals("VNPAY"))) {
            redirectAttributes.addFlashAttribute("error", "Phương thức thanh toán không hợp lệ");
            return "redirect:/order/checkout";
        }

        if (couponCode != null && (couponCode.length() > 50 || !couponCode.matches("^[A-Za-z0-9]*$"))) {
            redirectAttributes.addFlashAttribute("error", "Mã coupon không hợp lệ");
            return "redirect:/order/checkout";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        Order order = orderService.createOrder(user, fullName.trim(), email.trim(), phone.trim(), address.trim(), couponCode);

        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng của bạn trống!");
            return "redirect:/cart";
        }

        // Lưu phương thức thanh toán
        order.setPaymentMethod(paymentMethod);
        order.setStatus("PENDING"); // Trạng thái mặc định
        orderService.saveOrder(order);

        // Nếu thanh toán bằng chuyển khoản, hiển thị xác nhận thanh toán
        if ("BANK_TRANSFER".equals(paymentMethod)) {
            model.addAttribute("order", order);
            model.addAttribute("fullName", fullName);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            model.addAttribute("address", address);
            return "order/payment-confirmation";
        }

        // COD: chuyển tới trang chi tiết đơn hàng
        redirectAttributes.addFlashAttribute("success", "Đơn hàng đang chờ xử lý. Chúng tôi sẽ liên hệ với bạn sớm!");
        return "redirect:/order/" + order.getId();
    }

    @GetMapping("/vnpay-redirect")
    public String vnpayRedirect(@RequestParam Long orderId, 
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng!");
            return "redirect:/";
        }

        // Get client IP address
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = request.getRemoteAddr();
        }

        String paymentUrl = vnPayService.createPaymentUrl(
                String.valueOf(order.getId()),
                order.getFinalAmount() != null ? order.getFinalAmount().longValue() : order.getTotalAmount().longValue(),
                "Đơn hàng #" + order.getId(),
                clientIp
        );
        
        if (paymentUrl == null) {
            redirectAttributes.addFlashAttribute("error", "Lỗi tạo URL thanh toán VNPAY!");
            return "redirect:/order/" + orderId;
        }
        
        return "redirect:" + paymentUrl;
    }

    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails userDetails,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        logger.debug("viewOrder called for id {}", id);
        if (userDetails == null) {
            logger.debug("user not authenticated, redirect to login");
            return "redirect:/login";
        }
        try {
            Order order = orderService.getOrderById(id);
            if (order == null) {
                logger.warn("Order {} not found", id);
                model.addAttribute("error", "Không tìm thấy đơn hàng");
                return "order/detail";
            }
            if (order.getTotalAmount() == null) {
                logger.warn("Order {} has null totalAmount, defaulting to 0", id);
                order.setTotalAmount(0.0);
            }

            User user = userService.findByUsername(userDetails.getUsername());
            if (user == null || !order.getUser().getId().equals(user.getId())) {
                logger.warn("User {} does not own order {}", userDetails.getUsername(), id);
                model.addAttribute("error", "Bạn không có quyền xem đơn hàng này.");
                return "order/detail";
            }

            // Tạo QR code thanh toán chỉ khi thanh toán bằng BANK_TRANSFER
            String qrCodeData = null;
            if ("BANK_TRANSFER".equals(order.getPaymentMethod())) {
                try {
                    qrCodeData = qrCodeService.generatePaymentQR(
                            String.valueOf(order.getTotalAmount().intValue()),
                            String.valueOf(order.getId()),
                            "Cửa hàng sách"
                    );
                } catch (Exception e) {
                    logger.error("Error generating QR code for order {}", id, e);
                }
            }

            model.addAttribute("order", order);
            model.addAttribute("qrCode", qrCodeData);
            return "order/detail";
        } catch (Exception e) {
            logger.error("Unexpected error in viewOrder for id {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Đã xảy ra lỗi khi hiển thị đơn hàng.");
            return "redirect:/";
        }
    }

    @GetMapping("/{id}/payment-confirmation")
    public String paymentConfirmation(@PathVariable Long id,
                                     @AuthenticationPrincipal UserDetails userDetails,
                                     Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        Order order = orderService.getOrderById(id);
        if (order == null) {
            return "redirect:/";
        }
        if (order.getTotalAmount() == null) {
            logger.warn("Order {} has null totalAmount in paymentConfirmation, defaulting to 0", id);
            order.setTotalAmount(0.0);
        }

        User user = userService.findByUsername(userDetails.getUsername());
        if (!order.getUser().getId().equals(user.getId())) {
            return "redirect:/";
        }

        // Chỉ hiển thị trang này nếu phương thức là BANK_TRANSFER
        if (!"BANK_TRANSFER".equals(order.getPaymentMethod())) {
            return "redirect:/order/" + order.getId();
        }

        // Tạo QR code chuyển khoản
        String qrCodeData = qrCodeService.generatePaymentQR(
                String.valueOf(order.getTotalAmount().intValue()),
                String.valueOf(order.getId()),
                "Cửa hàng sách"
        );

        model.addAttribute("order", order);
        model.addAttribute("qrCode", qrCodeData);
        return "order/payment-confirmation";
    }

    @PostMapping("/{id}/confirm-payment")
    public String confirmPayment(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        Order order = orderService.getOrderById(id);
        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng!");
            return "redirect:/order/my-orders";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        if (!order.getUser().getId().equals(user.getId())) {
            return "redirect:/";
        }

        // Cập nhật trạng thái đơn hàng thành "WAITING_PAYMENT"
        order.setStatus("WAITING_PAYMENT");
        orderService.saveOrder(order);

        redirectAttributes.addFlashAttribute("success", "Cảm ơn bạn! Chúng tôi đã ghi nhận chuyển khoản của bạn. Admin sẽ xác nhận trong vòng 24 giờ.");
        return "redirect:/order/" + order.getId();
    }

    @GetMapping("/vnpay-return")
    public String vnPayReturn(@RequestParam Map<String, String> params,
                             RedirectAttributes redirectAttributes) {
        try {
            // Xác minh chữ ký từ VNPAY
            if (!vnPayService.validateResponse(params)) {
                redirectAttributes.addFlashAttribute("error", "Lỗi xác thực thanh toán. Vui lòng thử lại!");
                return "redirect:/order/my-orders";
            }

            String orderId = params.get("vnp_TxnRef");
            String responseCode = params.get("vnp_ResponseCode");
            
            Order order = orderService.getOrderById(Long.parseLong(orderId));
            if (order == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng!");
                return "redirect:/order/my-orders";
            }

            // Kiểm tra kết quả thanh toán
            if (vnPayService.isPaymentSuccessful(responseCode)) {
                // Thanh toán thành công
                order.setStatus("CONFIRMED");
                orderService.saveOrder(order);
                
                redirectAttributes.addFlashAttribute("success", "Thanh toán thành công! Đơn hàng của bạn đang được xử lý.");
                return "redirect:/order/" + orderId;
            } else {
                // Thanh toán thất bại
                redirectAttributes.addFlashAttribute("error", "Thanh toán thất bại! (Mã lỗi: " + responseCode + ")");
                return "redirect:/order/my-orders";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi xử lý kết quả thanh toán: " + e.getMessage());
            return "redirect:/order/my-orders";
        }
    }

    @GetMapping("/my-orders")
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("orders", orderService.getUserOrders(user));
        return "order/my-orders";
    }
}
