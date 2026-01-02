package com.boutique.repository;

import com.boutique.model.CartItem;
import com.boutique.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CartRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUser(User user);

    List<CartItem> findByUser_Id(Long userId);

    List<CartItem> findByUserAndName(User user, String name); // prevent duplicates

    void deleteAllByUser(User user);      // delete by User object
    void deleteByUser_Id(Long userId);    // delete by user ID
}
