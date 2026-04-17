package com.ecommerce.service;

import com.razorpay.*;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // 🔥 NEW: toggle for testing without real Razorpay
    @Value("${payment.test-mode:true}")
    private boolean testMode;

    /**
     * CREATE RAZORPAY ORDER
     */
    public String createOrder(int amount) throws RazorpayException {

        // ✅ TEST MODE (NO REAL PAYMENT)
        if (testMode) {
            JSONObject dummy = new JSONObject();
            dummy.put("id", "order_TEST_" + System.currentTimeMillis());
            dummy.put("amount", amount * 100);
            dummy.put("currency", "INR");
            return dummy.toString();
        }

        // ✅ REAL RAZORPAY ORDER
        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject options = new JSONObject();
        options.put("amount", amount * 100); // paise
        options.put("currency", "INR");
        options.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = client.orders.create(options);

        return order.toString();
    }

    /**
     * VERIFY PAYMENT SIGNATURE
     */
    public boolean verifyPayment(String orderId, String paymentId, String signature) {

        // ✅ TEST MODE → ALWAYS SUCCESS
        if (testMode) {
            return true;
        }

        try {
            String payload = orderId + "|" + paymentId;
            return Utils.verifySignature(payload, signature, keySecret);
        } catch (Exception e) {
            return false;
        }
    }
}