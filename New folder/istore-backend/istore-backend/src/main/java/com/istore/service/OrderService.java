package com.istore.service;

import com.istore.model.Order;
import com.istore.model.User;
import com.istore.repository.OrderRepository;
import com.istore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JavaMailSender mailSender;

    // Price Map - உன் HTML-ல இருந்த same prices
    private static final Map<String, Long> PRICE_MAP = new HashMap<>();
    static {
        PRICE_MAP.put("iPhone 16 Pro Max", 159900L);
        PRICE_MAP.put("iPhone 16 Pro", 134900L);
        PRICE_MAP.put("iPhone 16 Plus", 99900L);
        PRICE_MAP.put("iPhone 16", 79900L);
        PRICE_MAP.put("iPhone 15 Pro Max", 129900L);
        PRICE_MAP.put("iPhone 15 Pro", 109900L);
        PRICE_MAP.put("iPhone 15 Plus", 89900L);
        PRICE_MAP.put("iPhone 15", 69900L);
        PRICE_MAP.put("iPhone 14 Pro Max", 99900L);
        PRICE_MAP.put("iPhone 14 Pro", 84900L);
        PRICE_MAP.put("iPhone 14", 59900L);
        PRICE_MAP.put("iPhone 13 Pro Max", 89900L);
        PRICE_MAP.put("iPhone 13 Pro", 79900L);
        PRICE_MAP.put("iPhone 13", 49900L);
        PRICE_MAP.put("iPhone SE 3rd Gen", 39900L);
        PRICE_MAP.put("MacBook Pro M4", 199900L);
        PRICE_MAP.put("MacBook Air M3", 114900L);
        PRICE_MAP.put("iMac M4", 149900L);
        PRICE_MAP.put("Mac Mini M4", 59900L);
        PRICE_MAP.put("iPad Pro M4", 109900L);
        PRICE_MAP.put("iPad Air M2", 69900L);
        PRICE_MAP.put("iPad mini 7th Gen", 54900L);
        PRICE_MAP.put("iPad 10th Gen", 39900L);
        PRICE_MAP.put("AirPods Pro 2", 24900L);
        PRICE_MAP.put("AirPods Max", 59900L);
        PRICE_MAP.put("AirPods 4", 14900L);
        PRICE_MAP.put("Watch Ultra 2", 89900L);
        PRICE_MAP.put("Watch Series 10", 46900L);
        PRICE_MAP.put("Watch SE 2nd Gen", 29900L);
        PRICE_MAP.put("Apple Vision Pro", 349900L);
        PRICE_MAP.put("Vision Pro 2", 299900L);
        PRICE_MAP.put("Vision Air", 199900L);
        PRICE_MAP.put("Apple Pencil Pro", 14900L);
        PRICE_MAP.put("Magic Keyboard", 10900L);
        PRICE_MAP.put("AirTag (4 Pack)", 10900L);
        PRICE_MAP.put("MagSafe Charger", 4900L);
        PRICE_MAP.put("Studio Display", 179900L);
    }

    // ====== PLACE ORDER ======
    public Map<String, Object> placeOrder(String customerName, String customerEmail,
                                           String customerPhone, String model,
                                           String paymentMethod, String shippingAddress,
                                           String userEmail) {
        Map<String, Object> result = new HashMap<>();

        // Price check பண்ண
        Long price = PRICE_MAP.get(model);
        if (price == null) {
            result.put("success", false);
            result.put("message", "Invalid product selected.");
            return result;
        }

        // Tax calculate பண்ண (18% GST)
        long tax = Math.round(price * 0.18);
        long totalAmount = price + tax;

        // Order ID generate பண்ண
        String orderId = "IST-" + (1000 + new Random().nextInt(9000));

        // Order create பண்ண
        Order order = new Order();
        order.setOrderId(orderId);
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setCustomerPhone(customerPhone);
        order.setModel(model);
        order.setAmount(totalAmount);
        order.setPaymentMethod(paymentMethod);
        order.setShippingAddress(shippingAddress);
        order.setStatus(Order.OrderStatus.PROCESSING);

        // User link பண்ண
        Optional<User> userOpt = userRepository.findByEmail(userEmail);
        userOpt.ifPresent(order::setUser);

        orderRepository.save(order);

        // Email send பண்ண (try-catch - email fail ஆனாலும் order save ஆகும்)
        try {
            sendOrderConfirmationEmail(order, price, tax, totalAmount);
        } catch (Exception e) {
            System.out.println("⚠️ Email send failed: " + e.getMessage());
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        
        result.put("success", true);
        result.put("orderId", orderId);
        result.put("model", model);
        result.put("amount", "₹" + String.format("%,d", totalAmount));
        result.put("paymentMethod", paymentMethod);
        result.put("estimatedDelivery", order.getEstimatedDelivery().format(fmt));
        result.put("message", "Order placed successfully! Confirmation sent to " + customerEmail);
        return result;
    }

    // ====== GET ORDER HISTORY ======
    public Map<String, Object> getOrderHistory(String email) {
        Map<String, Object> result = new HashMap<>();

        List<Order> orders = orderRepository.findByCustomerEmailOrderByOrderDateDesc(email);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");

        List<Map<String, Object>> orderList = new ArrayList<>();
        for (Order o : orders) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("orderId", o.getOrderId());
            orderMap.put("model", o.getModel());
            orderMap.put("amount", "₹" + String.format("%,d", o.getAmount()));
            orderMap.put("paymentMethod", o.getPaymentMethod());
            orderMap.put("status", o.getStatus().toString());
            orderMap.put("orderDate", o.getOrderDate().format(fmt));
            orderMap.put("estimatedDelivery", o.getEstimatedDelivery().format(fmt));
            orderList.add(orderMap);
        }

        result.put("success", true);
        result.put("orders", orderList);
        result.put("totalOrders", orders.size());
        return result;
    }

    // ====== SEND CONFIRMATION EMAIL ======
    private void sendOrderConfirmationEmail(Order order, long price, long tax, long total) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(order.getCustomerEmail());
        message.setSubject("✅ Order Confirmed - " + order.getOrderId() + " | iStore");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        DateTimeFormatter fmtDate = DateTimeFormatter.ofPattern("dd MMM yyyy");

        String emailBody = 
            "Dear " + order.getCustomerName() + ",\n\n" +
            "🎉 Your order has been confirmed!\n\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "ORDER DETAILS\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "Order ID      : " + order.getOrderId() + "\n" +
            "Product       : " + order.getModel() + "\n" +
            "Order Date    : " + order.getOrderDate().format(fmt) + "\n" +
            "Est. Delivery : " + order.getEstimatedDelivery().format(fmtDate) + "\n\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "PAYMENT SUMMARY\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "Subtotal      : ₹" + String.format("%,d", price) + "\n" +
            "GST (18%)     : ₹" + String.format("%,d", tax) + "\n" +
            "Shipping      : Free\n" +
            "Total         : ₹" + String.format("%,d", total) + "\n" +
            "Payment       : " + order.getPaymentMethod() + "\n\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "SHIPPING ADDRESS\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            order.getShippingAddress() + "\n\n" +
            "For support: support@istore.com | +91 1800-123-4567\n\n" +
            "Thank you for shopping with iStore! 🍎\n" +
            "Team iStore";

        message.setText(emailBody);

        mailSender.send(message);
        System.out.println("✅ Confirmation email sent to: " + order.getCustomerEmail());
    }
}
