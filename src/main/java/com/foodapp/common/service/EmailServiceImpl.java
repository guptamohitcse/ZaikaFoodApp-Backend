package com.foodapp.common.service;

import com.foodapp.auth.entity.User;
import com.foodapp.order.entity.Order;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.admin.email:zaikafoods.support@gmail.com}")
    private String adminEmail;

    @Value("${app.site.url:http://localhost:5173}")
    private String siteUrl;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendRegistrationEmails(User user) {
        String support = (mailUsername != null && !mailUsername.isBlank()) ? mailUsername : adminEmail;
        String userHtml = EmailTemplates.welcomeHtml(user, siteUrl, support);
        String adminHtml = EmailTemplates.adminRegistrationHtml(user, support);

        sendHtmlAsync(user.getEmail(), "Welcome to Zaika Foods, " + user.getFullName() + "!", userHtml);
        if (adminEmail != null && !adminEmail.isBlank()) {
            sendHtmlAsync(adminEmail, "New Customer Registered: " + user.getUsername(), adminHtml);
        }
    }

    @Override
    public void sendOrderInvoiceEmail(User user, Order order) {
        String support = (mailUsername != null && !mailUsername.isBlank()) ? mailUsername : adminEmail;
        String html = EmailTemplates.orderHtml(user, order, siteUrl, support);

        sendHtmlAsync(user.getEmail(), "Order confirmed #" + order.getId() + " - Zaika Foods", html);
        if (adminEmail != null && !adminEmail.isBlank()) {
            sendHtmlAsync(adminEmail, "New Order #" + order.getId() + " (" + user.getUsername() + ") - Zaika Foods", html);
        }
    }

    @Override
    public void sendOtpEmail(String toEmail, String fullName, String otp) {
        String support = (mailUsername != null && !mailUsername.isBlank()) ? mailUsername : adminEmail;
        String html = EmailTemplates.otpHtml(fullName, otp, support);
        sendHtmlAsync(toEmail, "Your Password Reset OTP - Zaika Foods", html);
    }

    @Override
    public void sendOrderStatusUpdateEmail(User user, Order order, String stage, String headline, String details) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) return;
        String support = (mailUsername != null && !mailUsername.isBlank()) ? mailUsername : adminEmail;
        String trackUrl = siteUrl + "/orders/" + order.getId();
        String safeName = user.getFullName() != null ? user.getFullName() : user.getUsername();
        String html = """
            <div style="font-family:'Segoe UI',Arial,sans-serif;max-width:600px;margin:0 auto;background:#fff8f2;border:2px solid #F91914;border-radius:18px;overflow:hidden;">
              <div style="background:#F91914;padding:22px 26px;color:#F5E3CD;">
                <h2 style="margin:0;font-size:22px;">Zaika Foods &bull; Order #%d</h2>
                <p style="margin:4px 0 0;font-size:13px;opacity:0.9;">%s</p>
              </div>
              <div style="padding:24px 26px;color:#1a0a06;">
                <p style="font-size:15px;margin-top:0;">Hi <strong>%s</strong>,</p>
                <p style="font-size:15px;line-height:1.6;">%s</p>
                <div style="background:#ffffff;border:1px solid #f0dfd1;border-radius:12px;padding:14px 16px;margin:18px 0;font-size:13px;">
                  <strong>Order Total:</strong> &#8377;%s<br/>
                  <strong>Status:</strong> <span style="color:#F91914;font-weight:700;">%s</span>
                </div>
                <a href="%s" style="display:inline-block;padding:12px 24px;background:#F91914;color:#F5E3CD;text-decoration:none;font-weight:700;border-radius:999px;font-size:13px;">
                  Track Your Order
                </a>
                <p style="margin-top:24px;font-size:12px;color:#6b4c3b;">Need help? Reply to %s</p>
              </div>
            </div>
            """.formatted(order.getId(), headline, safeName, details, order.getTotal().toPlainString(), stage.replace('_', ' '), trackUrl, support);

        sendHtmlAsync(user.getEmail(), headline + " (Order #" + order.getId() + ") - Zaika Foods", html);
    }

    private void sendHtmlAsync(String to, String subject, String htmlBody) {
        if (mailUsername == null || mailUsername.isBlank()) {
            log.info("Mail skipped (MAIL_USERNAME not configured). Would send [{}] to {}", subject, to);
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setFrom(mailUsername, "Zaika Foods");
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(htmlBody, true);

                ClassPathResource logo = new ClassPathResource("static/zaika-foods-logo.png");
                if (logo.exists()) {
                    helper.addInline("zaikalogo", logo, "image/png");
                }

                mailSender.send(message);
                log.info("Sent email [{}] to {}", subject, to);
            } catch (Exception ex) {
                log.warn("Failed to send email [{}] to {}: {}", subject, to, ex.getMessage());
            }
        });
    }
}
