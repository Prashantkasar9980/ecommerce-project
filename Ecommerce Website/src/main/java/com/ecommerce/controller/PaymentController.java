package com.ecommerce.controller;

import com.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-order")
    public String createOrder(@RequestParam int amount) throws Exception {
        return paymentService.createOrder(amount);
    }

    @PostMapping("/verify")
    public String verify(@RequestParam String orderId,
                         @RequestParam String paymentId,
                         @RequestParam String signature) throws Exception {

        boolean isValid = paymentService.verifyPayment(orderId, paymentId, signature);

        return isValid ? "Payment Verified" : "Invalid Payment";
    }
}