package com.boutique.service;

import com.boutique.model.CartItem;
import com.boutique.model.User;
import com.boutique.repository.CartRepository;
import com.boutique.repository.UserRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
    }

    // Get all cart items for a user
    public List<CartItem> getCartItems(Long userId) {
        return cartRepository.findByUser_Id(userId);
    }

    // Add item to user's cart
    public CartItem addToCart(Long userId, CartItem item) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<CartItem> existingItems = cartRepository.findByUserAndName(user, item.getName());
        if (!existingItems.isEmpty()) {
            CartItem existing = existingItems.get(0);
            existing.setQuantity(existing.getQuantity() + item.getQuantity());
            return cartRepository.save(existing);
        }

        item.setUser(user);
        item.setUsername(user.getUsername());
        return cartRepository.save(item);
    }

    // Remove single item by ID
    @Transactional
    public void removeFromCart(Long itemId) {
        if (!cartRepository.existsById(itemId)) {
            throw new RuntimeException("Cart item not found");
        }
        cartRepository.deleteById(itemId);
    }

    // Clear entire cart by userId
    @Transactional
    public void clearCartByUserId(Long userId) {
        cartRepository.deleteByUser_Id(userId);
    }

    // Update quantity of a cart item
    public CartItem updateQuantity(Long id, int quantity) {
        CartItem item = cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        item.setQuantity(quantity);
        return cartRepository.save(item);
    }
}
