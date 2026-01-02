package com.boutique.service;

import com.boutique.model.CartItem;
import com.boutique.model.OrderItem;
import com.boutique.model.Payment;
import com.boutique.repository.CartRepository;
import com.boutique.repository.OrderItemRepository;
import com.boutique.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository,
                          OrderItemRepository orderItemRepository,
                          CartRepository cartRepository) {
        this.paymentRepository = paymentRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
    }

    public Payment savePayment(Payment payment) {
        return paymentRepository.save(payment);
    }

    public List<Payment> getPaymentsByUser(Long userId) {
        return paymentRepository.findByUserId(userId);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId).orElse(null);
    }
    
    @Transactional
    public Payment completePayment(Payment payment) {
        Payment savedPayment = paymentRepository.save(payment);

        List<CartItem> cartItems = cartRepository.findByUser_Id(savedPayment.getUserId());
        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setPaymentId(savedPayment.getId());
            oi.setProductId(ci.getId());
            oi.setProductName(ci.getName());
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(ci.getPrice());
            oi.setUsername(ci.getUsername());
            oi.setImage(ci.getImage());
            orderItemRepository.save(oi);
        }

        cartRepository.deleteByUser_Id(savedPayment.getUserId());
        return savedPayment;
    }
}
