package com.boutique.controller;

import com.boutique.model.Admin;
import com.boutique.model.OrderItem;
import com.boutique.model.Payment;
import com.boutique.model.User;
import com.boutique.repository.AdminRepository;
import com.boutique.repository.OrderItemRepository;
import com.boutique.repository.PaymentRepository;
import com.boutique.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final OrderItemRepository orderItemRepository;

    public AdminController(AdminRepository adminRepository,
                           UserRepository userRepository,
                           PaymentRepository paymentRepository,
                           OrderItemRepository orderItemRepository) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // Admin login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Admin loginRequest) {
        Admin admin = adminRepository.findByUsername(loginRequest.getUsername());
        if (admin != null && admin.getPassword().equals(loginRequest.getPassword())) {
            return ResponseEntity.ok(admin);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }

    // All users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // All payments/orders
    @GetMapping("/orders")
    public List<Payment> getAllOrders() {
        return paymentRepository.findAll();
    }

    // Update order status
    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        Payment order = paymentRepository.findById(id).orElse(null);
        if (order != null) {
            order.setStatus(status);
            paymentRepository.save(order);
            return ResponseEntity.ok(order);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");
    }

    // Get items of a specific order
    @GetMapping("/orders/{orderId}/items")
    public List<OrderItem> getOrderItems(@PathVariable Long orderId) {
        return orderItemRepository.findByPaymentId(orderId);
    }
}
