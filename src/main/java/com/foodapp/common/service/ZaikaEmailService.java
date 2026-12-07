package com.foodapp.common.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class ZaikaEmailService {

    private static final Logger log = LoggerFactory.getLogger(ZaikaEmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final Environment environment;
    private final String emailMode;
    private final String fromAddress;

    public ZaikaEmailService(
            JavaMailSender mailSender,
            TemplateEngine templateEngine,
            Environment environment,
            @Value("${app.email.mode:smtp}") String emailMode,
            @Value("${spring.mail.username:noreply@zaika.dining}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.environment = environment;
        this.emailMode = emailMode;
        this.fromAddress = fromAddress;
    }

    @Async
    public void sendOtpEmail(String to, String heading, String message, String otpCode) {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));
        if (isDev && "console".equalsIgnoreCase(emailMode)) {
            // Only allowed in dev profile when EMAIL_MODE=console
            log.info("[DEV EMAIL] To={} | Subject={} | OTP={}", to, heading, otpCode);
            return;
        }
        sendHtml(to, "Zaika — " + heading, heading, message, otpCode,
                "This code expires in 10 minutes. Never share it with anyone.");
    }

    @Async
    public void sendSecurityAlert(String to, String heading, String message) {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));
        if (isDev && "console".equalsIgnoreCase(emailMode)) {
            log.info("[DEV SECURITY EMAIL] To={} | Subject={} | {}", to, heading, message);
            return;
        }
        sendHtml(to, "Zaika Security — " + heading, heading, message, null,
                "If this wasn't you, reset your password immediately and review your active sessions.");
    }

    private void sendHtml(String to, String subject, String heading, String message, String otpCode, String footerNote) {
        try {
            Context ctx = new Context();
            ctx.setVariable("subject", subject);
            ctx.setVariable("heading", heading);
            ctx.setVariable("message", message);
            ctx.setVariable("otpCode", otpCode);
            ctx.setVariable("footerNote", footerNote);

            String html = templateEngine.process("email/zaika-notification", ctx);
            String plainText = heading + "\n\n" + message + (otpCode != null ? "\n\nCode: " + otpCode : "") + "\n\n" + footerNote;

            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
            helper.setFrom(fromAddress.isBlank() ? "noreply@zaika.dining" : fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(plainText, html);
            mailSender.send(mime);
        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", to, ex.getMessage());
        }
    }
}
