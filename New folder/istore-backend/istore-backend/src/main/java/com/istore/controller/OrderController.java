package com.istore.controller;

import com.istore.config.JwtUtil;
import com.istore.model.Order;
import com.istore.repository.OrderRepository;
import com.istore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private OrderRepository orderRepository;

    // ====== PLACE ORDER - POST /api/orders/place ======
    @PostMapping("/place")
    public ResponseEntity<Map<String, Object>> placeOrder(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        String customerName    = body.get("customerName");
        String customerEmail   = body.get("customerEmail");
        String customerPhone   = body.get("customerPhone");
        String model           = body.get("model");
        String paymentMethod   = body.get("paymentMethod");
        String shippingAddress = body.get("shippingAddress");

        if (customerName == null || customerEmail == null || customerPhone == null
                || model == null || shippingAddress == null) {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "All fields are required."));
        }

        if (!customerPhone.matches("^[6-9][0-9]{9}$")) {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Invalid phone number."));
        }

        Map<String, Object> result = orderService.placeOrder(
            customerName, customerEmail, customerPhone,
            model, paymentMethod, shippingAddress, customerEmail
        );

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    // ====== MY ORDERS - GET /api/orders/my-orders ======
    // Frontend இப்போ இந்த endpoint call பண்றது — JWT token-இல் இருந்து email எடுத்து orders return பண்ணும்
    @GetMapping("/my-orders")
    public ResponseEntity<Map<String, Object>> getMyOrders(
            @RequestHeader("Authorization") String authHeader) {

        String email = getEmailFromHeader(authHeader);

        if (email == null) {
            return ResponseEntity.status(401)
                .body(Map.of("success", false, "message", "Invalid or expired token. Please login again."));
        }

        try {
            List<Order> orders = orderRepository.findByCustomerEmailOrderByOrderDateDesc(email);

            List<Map<String, Object>> orderList = new ArrayList<>();
            for (Order o : orders) {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("orderId",       o.getOrderId());
                map.put("model",         o.getModel());
                map.put("totalAmount",   o.getAmount());
                map.put("paymentMethod", o.getPaymentMethod() != null ? o.getPaymentMethod() : "—");
                map.put("status",        o.getStatus() != null ? o.getStatus().name() : "PROCESSING");
                map.put("orderDate",     o.getOrderDate() != null ? o.getOrderDate().toString() : "");
                orderList.add(map);
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", true);
            response.put("orders",  orderList);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(Map.of("success", false, "message", "Error fetching orders: " + e.getMessage()));
        }
    }

    // ====== ORDER HISTORY - GET /api/orders/history?email=... ======
    // (பழைய endpoint — backward compatibility-க்கு வைச்சிருக்கோம்)
    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getOrderHistory(@RequestParam("email") String email) {
        Map<String, Object> result = orderService.getOrderHistory(email);
        return ResponseEntity.ok(result);
    }

    // ====== HELPER: Header-ல இருந்து email எடுக்க ======
    private String getEmailFromHeader(String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) return null;
            return jwtUtil.getEmailFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }
}