package com.boutique.controller;

import com.boutique.model.CartItem;
import com.boutique.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{userId}")
    public List<CartItem> getCart(@PathVariable Long userId) {
        return cartService.getCartItems(userId);
    }

    @PostMapping("/add")
    public CartItem addToCart(@RequestBody CartItem item) {
        if (item.getUserId() == null) {
            throw new RuntimeException("User ID is required to add item");
        }
        return cartService.addToCart(item.getUserId(), item);
    }

    @DeleteMapping("/delete/{itemId}")
    public ResponseEntity<Map<String, Object>> deleteItem(@PathVariable Long itemId) {
        cartService.removeFromCart(itemId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Item removed"));
    }

    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<Map<String, Object>> clearCart(@PathVariable Long userId) {
        cartService.clearCartByUserId(userId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Cart cleared successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CartItem> updateQuantity(@PathVariable Long id, @RequestBody CartItem updatedItem) {
        CartItem item = cartService.updateQuantity(id, updatedItem.getQuantity());
        return ResponseEntity.ok(item);
    }
}
