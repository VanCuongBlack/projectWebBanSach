package com.example.ecommerce.service;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderItem;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final com.example.ecommerce.service.CouponService couponService;

    public Order createOrder(User user, String fullName, String email, String phone, String address, String couponCode) {
        logger.info("Creating order for user: {}, email: {}", user.getId(), email);
        
        Cart cart = cartRepository.findByUser(user).orElse(null);
        if (cart == null || cart.getItems().isEmpty()) {
            logger.warn("Cannot create order: cart is empty for user: {}", user.getId());
            return null;
        }

        Order order = new Order();
        order.setUser(user);
        order.setFullName(fullName);
        order.setEmail(email);
        order.setPhone(phone);
        order.setAddress(address);
        order.setStatus("PENDING");

        double totalAmount = 0;
        for (var cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getProduct().getPrice());
            order.getItems().add(orderItem);
            totalAmount += orderItem.getSubtotal();
        }

        order.setTotalAmount(totalAmount);

        // apply coupon if provided
        double discount = 0.0;
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            com.example.ecommerce.entity.Coupon coupon = couponService.getCouponByCode(couponCode.trim());
            if (coupon != null && coupon.isValid()) {
                discount = couponService.calculateDiscount(coupon, totalAmount);
                couponService.useCoupon(coupon.getCode());
                order.setCouponCode(coupon.getCode());
                logger.info("Applied coupon {} for order, discount: {}", couponCode, discount);
            }
        }
        order.setDiscountAmount(discount);
        order.setFinalAmount(totalAmount - discount);

        Order savedOrder = orderRepository.save(order);
        logger.info("Order created successfully: OrderID={}, UserID={}, Amount={}", savedOrder.getId(), user.getId(), savedOrder.getFinalAmount());

        // Clear cart after order
        cart.getItems().clear();
        cartRepository.save(cart);

        return savedOrder;
    }

    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public void updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(status);
            orderRepository.save(order);
        }
    }

    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }
}
