package com.ecommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    private void sendHtmlEmail(String to, String subject, String content) {

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Email sending failed");
        }
    }

    public void sendWelcomeEmail(String email, String name) {

        String content = "<h2>Welcome " + name + "</h2>" +
                "<p>Your account created successfully.</p>";

        sendHtmlEmail(email, "Welcome", content);
    }

    public void sendPasswordChangedEmail(String email, String name) {

        String content = "<h3>Password Updated</h3>" +
                "<p>Hello " + name + ", password changed successfully.</p>";

        sendHtmlEmail(email, "Password Changed", content);
    }

    public void sendResetPasswordEmail(String email, String name, String link) {

        String content = "<h3>Reset Password</h3>" +
                "<p>Hello " + name + "</p>" +
                "<a href='" + link + "'>Click to reset</a>";

        sendHtmlEmail(email, "Reset Password", content);
    }

    public void sendOrderPlacedEmail(String email, String name) {

        String content = "<h3>Order Confirmed</h3>" +
                "<p>Hello " + name + ", your order is placed.</p>";

        sendHtmlEmail(email, "Order Placed", content);
    }

    public void sendOutForDeliveryEmail(String email, String name, String partner, String phone) {

        String content = "<h3>Out for Delivery</h3>" +
                "<p>Partner: " + partner + " (" + phone + ")</p>";

        sendHtmlEmail(email, "Out for Delivery", content);
    }

    public void sendDeliveredEmail(String email, String name) {

        String content = "<h3>Delivered</h3>" +
                "<p>Your order delivered successfully.</p>";

        sendHtmlEmail(email, "Delivered", content);
    }
}