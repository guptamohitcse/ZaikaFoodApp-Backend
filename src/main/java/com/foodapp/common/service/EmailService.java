package com.foodapp.common.service;

import com.foodapp.auth.entity.User;
import com.foodapp.order.entity.Order;

public interface EmailService {
    void sendRegistrationEmails(User user);
    void sendOrderInvoiceEmail(User user, Order order);
    void sendOtpEmail(String toEmail, String fullName, String otp);
    void sendOrderStatusUpdateEmail(User user, Order order, String stage, String headline, String details);
}
