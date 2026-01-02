package com.boutique.controller;

import com.boutique.model.CartItem;
import com.boutique.model.OrderItem;
import com.boutique.model.Payment;
import com.boutique.service.CartService;
import com.boutique.service.PaymentService;
import com.boutique.repository.OrderItemRepository;
import com.boutique.dto.PaymentRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;
    private final CartService cartService;
    private final OrderItemRepository orderItemRepository;

    public PaymentController(PaymentService paymentService, CartService cartService, OrderItemRepository orderItemRepository) {
        this.paymentService = paymentService;
        this.cartService = cartService;
        this.orderItemRepository = orderItemRepository;
    }

    // ✅ Called by frontend after successful Razorpay payment
    @PostMapping("/verify-payment")
    public ResponseEntity<Map<String, Object>> verifyPayment(@RequestBody PaymentRequest request) {
        Map<String, Object> response = new HashMap<>();

        if (request.getRazorpayPaymentId() == null || request.getRazorpayPaymentId().isEmpty()) {
            response.put("success", false);
            response.put("message", "Payment not completed");
            return ResponseEntity.ok(response);
        }

        try {
            Payment payment = new Payment();
            payment.setUserId(request.getUserId());
            payment.setAmount(BigDecimal.valueOf(request.getAmount()));
            payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
            payment.setStatus("Received");

            // Return the saved payment with ID
            Payment savedPayment = paymentService.completePayment(payment);

            response.put("success", true);
            response.put("paymentId", savedPayment.getId());
            response.put("message", "Payment verified and order created successfully.");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Payment processing failed. Cart not cleared.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }



    // ✅ Admin: view all payments
    @GetMapping("/payments")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // ✅ User: view own payments
    @GetMapping("/payments/user/{userId}")
    public ResponseEntity<List<Payment>> getPaymentsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getPaymentsByUser(userId));
    }

    // ✅ Update order status
    @PutMapping("/payments/{paymentId}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable Long paymentId,
            @RequestParam String status) {

        Payment payment = paymentService.getPaymentById(paymentId);
        if (payment == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Payment not found"));
        }

        payment.setStatus(status);
        paymentService.savePayment(payment);  // ✅ fixed
        
        return ResponseEntity.ok(Map.of("success", true, "status", status));
    }
 // Get order items for a specific payment/order
    @GetMapping("/orders/{paymentId}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable Long paymentId) {
        List<OrderItem> items = orderItemRepository.findByPaymentId(paymentId);
        return ResponseEntity.ok(items);
    }

}
