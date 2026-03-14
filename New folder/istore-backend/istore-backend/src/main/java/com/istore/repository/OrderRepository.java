package com.istore.repository;

import com.istore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Email-ஆல் orders find பண்ண
	 
    List<Order> findByCustomerEmailOrderByOrderDateDesc(String email);

    // Order ID-ஆல் find பண்ண
    Optional<Order> findByOrderId(String orderId);

    // User ID-ஆல் orders find பண்ண
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);
}
