package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import com.ecommerce.enums.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.enums.PaymentMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ecommerce.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.cache.annotation.CacheEvict;

@Service
public class OrderService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PaymentService paymentService;

    @CacheEvict(value = "recommendations", key = "#userId")
    public Order placeOrder(Long userId, PaymentMethod paymentMethod) {

        // 1️⃣ FETCH CART
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // 2️⃣ FETCH USER
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 3️⃣ CREATE ORDER
        Order order = new Order();
        order.setUserId(userId);
        order.setCreatedAt(LocalDateTime.now());
        order.setPaymentMethod(paymentMethod);

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        // 4️⃣ PROCESS CART ITEMS
        for (CartItem cartItem : cart.getItems()) {

            Product product = cartItem.getProduct();

            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            // Reduce stock
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            // Create order item
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());

            BigDecimal price = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            item.setPrice(price);

            total = total.add(price);
            items.add(item);
        }

        order.setItems(items);
        order.setTotalPrice(total);

        // 5️⃣ PAYMENT LOGIC
        if (paymentMethod == PaymentMethod.COD) {

            order.setStatus(OrderStatus.CONFIRMED);
            order.setPaymentStatus(PaymentStatus.PENDING);

        } else if (paymentMethod == PaymentMethod.ONLINE) {

            order.setStatus(OrderStatus.CONFIRMED);
            order.setPaymentStatus(PaymentStatus.PENDING);

            try {
                // 🔥 Create Razorpay Order
                String razorpayResponse = paymentService.createOrder(total.intValue());

                org.json.JSONObject json = new org.json.JSONObject(razorpayResponse);

                String razorpayOrderId = json.getString("id");

                // Save Razorpay Order ID
                order.setRazorpayOrderId(razorpayOrderId);

            } catch (Exception e) {
                throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage());
            }
        }

        // 6️⃣ SAVE ORDER
        Order savedOrder = orderRepository.save(order);

        // 7️⃣ CLEAR CART (IMPORTANT)
        cart.getItems().clear();
        cartRepository.save(cart);

        // 8️⃣ SEND EMAIL
        emailService.sendOrderPlacedEmail(user.getEmail(), user.getName());

        return savedOrder;
    }

    // ✅ VERIFY PAYMENT (ONLINE)
    public Order verifyPayment(String razorpayOrderId, String paymentId, String signature) {

        // 1️⃣ Find order in DB
        Order order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        // 2️⃣ Check if payment method is ONLINE
        if (order.getPaymentMethod() == PaymentMethod.ONLINE) {

            boolean isValid;
            try {
                // ✅ For real Razorpay verification
                isValid = paymentService.verifyPayment(razorpayOrderId, paymentId, signature);
            } catch (Exception e) {
                throw new RuntimeException("Error verifying payment: " + e.getMessage());
            }

            // 3️⃣ If signature is invalid, throw exception
            if (!isValid) {
                throw new RuntimeException("Invalid payment signature");
            }

            // 4️⃣ Mark payment as successful
            order.setPaymentStatus(PaymentStatus.SUCCESS);
            order.setRazorpayPaymentId(paymentId);
            order.setRazorpaySignature(signature);
        }

        // 5️⃣ Update order status
        order.setStatus(OrderStatus.CONFIRMED);

        // 6️⃣ Save changes
        return orderRepository.save(order);
    }

    // ✅ PROCESS ORDER
    public Order processOrder(Long orderId) {

        Order order = getOrder(orderId);
        order.setStatus(OrderStatus.PROCESSING);

        return orderRepository.save(order);
    }

    // ✅ ASSIGN STAFF
    public Order assignStaff(Long orderId, Long staffId) {

        Order order = getOrder(orderId);

        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found"));

        // ✅ VALIDATION
        if (staff.getRoleType() != RoleType.STAFF) {
            throw new RuntimeException("User is not STAFF");
        }

        order.setAssignedStaffId(staffId);
        order.setAssignedAt(LocalDateTime.now());

        order.setDeliveryPartnerName(staff.getName());
        order.setDeliveryPartnerPhone("Auto");

        order.setStatus(OrderStatus.SHIPPED);

        return orderRepository.save(order);
    }

    // ✅ OUT FOR DELIVERY
    public Order outForDelivery(Long orderId) {

        Order order = getOrder(orderId);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        User user = userRepository.findById(order.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        emailService.sendOutForDeliveryEmail(
                user.getEmail(),
                user.getName(),
                order.getDeliveryPartnerName(),
                order.getDeliveryPartnerPhone()
        );

        return orderRepository.save(order);
    }

    // ✅ COMPLETE ORDER (COD + ONLINE)
    public Order completeOrder(Long orderId) {

        Order order = getOrder(orderId);

        order.setStatus(OrderStatus.DELIVERED);

        // 🔥 COD PAYMENT COMPLETE HERE
        if (order.getPaymentMethod() == PaymentMethod.COD) {
            order.setPaymentStatus(PaymentStatus.SUCCESS);
        }

        User user = userRepository.findById(order.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        emailService.sendDeliveredEmail(user.getEmail(), user.getName());

        return orderRepository.save(order);
    }

    // ✅ GET USER ORDERS
    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    private Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }
}