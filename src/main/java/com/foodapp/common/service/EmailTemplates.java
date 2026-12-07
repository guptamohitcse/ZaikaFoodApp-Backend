package com.foodapp.common.service;

import com.foodapp.auth.entity.User;
import com.foodapp.order.entity.Order;
import com.foodapp.order.entity.OrderItem;

import java.math.BigDecimal;
import java.time.Year;
import java.time.format.DateTimeFormatter;

public final class EmailTemplates {

    private static final String NAME = "Zaika Foods";
    private static final String MAROON = "#6B1A26";
    private static final String SAFFRON = "#F2A62C";
    private static final String CREAM = "#FBEFD5";
    private static final String TEXT = "#3A2A2A";
    private static final String MUTED = "#8A7A74";

    private EmailTemplates() {}

    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String button(String label, String url) {
        return "<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin:24px 0;\"><tr>"
                + "<td style=\"background:" + SAFFRON + ";border-radius:6px;\">"
                + "<a href=\"" + esc(url) + "\" style=\"display:inline-block;padding:13px 28px;color:" + MAROON
                + ";font-weight:bold;font-size:15px;text-decoration:none;\">" + esc(label) + "</a>"
                + "</td></tr></table>";
    }

    private static String layout(String preheader, String body, String supportEmail) {
        return "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + NAME + "</title></head>"
                + "<body style=\"margin:0;padding:0;background:#F6F1EA;font-family:Arial,Helvetica,sans-serif;color:" + TEXT + ";\">"
                + "<div style=\"display:none;max-height:0;overflow:hidden;opacity:0;\">" + esc(preheader) + "</div>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:#F6F1EA;\">"
                + "<tr><td align=\"center\" style=\"padding:24px 12px;\">"
                + "<table role=\"presentation\" width=\"600\" cellpadding=\"0\" cellspacing=\"0\" style=\"max-width:600px;width:100%;background:#ffffff;border-radius:12px;overflow:hidden;\">"
                + "<tr><td align=\"center\" style=\"background:" + MAROON + ";padding:26px 20px;\">"
                + "<img src=\"cid:zaikalogo\" width=\"72\" height=\"72\" alt=\"" + NAME + "\" style=\"display:block;border-radius:50%;border:2px solid " + SAFFRON + ";\">"
                + "<div style=\"color:" + CREAM + ";font-size:22px;font-weight:bold;letter-spacing:1px;margin-top:12px;\">" + NAME + "</div>"
                + "<div style=\"color:" + SAFFRON + ";font-size:13px;margin-top:4px;\">Fresh. Flavourful. Delivered.</div>"
                + "</td></tr>"
                + "<tr><td style=\"padding:32px 32px 8px 32px;font-size:15px;line-height:1.7;color:" + TEXT + ";\">" + body + "</td></tr>"
                + "<tr><td style=\"padding:8px 32px 32px 32px;font-size:15px;line-height:1.7;color:" + TEXT + ";\">"
                + "Warm regards,<br><strong style=\"color:" + MAROON + ";\">Team " + NAME + "</strong></td></tr>"
                + "<tr><td align=\"center\" style=\"background:" + CREAM + ";padding:20px 24px;font-size:12px;line-height:1.7;color:" + MUTED + ";\">"
                + "Need help? Write to <a href=\"mailto:" + esc(supportEmail) + "\" style=\"color:" + MAROON + ";\">" + esc(supportEmail) + "</a><br>"
                + "&copy; " + Year.now().getValue() + " " + NAME + ". All rights reserved.<br>"
                + "You received this email because you registered or placed an order on our website."
                + "</td></tr></table></td></tr></table></body></html>";
    }

    public static String welcomeHtml(User user, String siteUrl, String supportEmail) {
        String body = "<h2 style=\"margin:0 0 14px 0;color:" + MAROON + ";font-size:24px;\">Welcome to " + NAME + ", " + esc(user.getFullName()) + "!</h2>"
                + "<p style=\"margin:0 0 12px 0;\">Thank you for creating your account. We are delighted to have you with us.</p>"
                + "<p style=\"margin:0 0 12px 0;\">From freshly cooked favourites to special family meals, everything on our menu is prepared with care and delivered to your door.</p>"
                + button("Explore our menu", siteUrl)
                + "<p style=\"margin:0;\">Your account email: <strong>" + esc(user.getEmail()) + "</strong></p>";
        return layout("Your account is ready. Explore our menu.", body, supportEmail);
    }

    public static String adminRegistrationHtml(User user, String supportEmail) {
        String body = "<h2 style=\"margin:0 0 14px 0;color:" + MAROON + ";font-size:22px;\">New Customer Registered</h2>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:" + CREAM + ";border-radius:8px;\">"
                + "<tr><td style=\"padding:16px;font-size:14px;line-height:1.8;\">"
                + "<strong>Name:</strong> " + esc(user.getFullName()) + "<br>"
                + "<strong>Username:</strong> @" + esc(user.getUsername()) + "<br>"
                + "<strong>Email:</strong> " + esc(user.getEmail()) + "<br>"
                + "<strong>Role:</strong> " + esc(user.getRole().name())
                + "</td></tr></table>";
        return layout("New registration on Zaika Foods.", body, supportEmail);
    }

    public static String orderHtml(User user, Order order, String siteUrl, String supportEmail) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        StringBuilder rows = new StringBuilder();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItem it : order.getItems()) {
            BigDecimal line = it.getUnitPrice().multiply(BigDecimal.valueOf(it.getQuantity()));
            subtotal = subtotal.add(line);
            rows.append("<tr><td style=\"padding:12px 8px;border-bottom:1px solid #EFE6DA;font-size:14px;\"><strong>")
                .append(esc(it.getName())).append("</strong><br><span style=\"color:").append(MUTED)
                .append(";\">Qty: ").append(it.getQuantity()).append("</span></td>")
                .append("<td align=\"right\" style=\"padding:12px 0;border-bottom:1px solid #EFE6DA;font-size:14px;white-space:nowrap;\">&#8377;")
                .append(line).append("</td></tr>");
        }

        BigDecimal delivery = order.getTotal().subtract(subtotal).max(BigDecimal.ZERO);
        String addr = (order.getHouseNumber() != null ? order.getHouseNumber() + ", " : "")
                + (order.getCity() != null ? order.getCity() + ", " : "")
                + (order.getState() != null ? order.getState() + " - " : "")
                + (order.getPincode() != null ? order.getPincode() : "");

        String body = "<h2 style=\"margin:0 0 14px 0;color:" + MAROON + ";font-size:24px;\">Thank you for your order, " + esc(user.getFullName()) + "!</h2>"
                + "<p style=\"margin:0 0 16px 0;\">Your order has been confirmed and our kitchen is getting started.</p>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:" + CREAM + ";border-radius:8px;margin-bottom:20px;\">"
                + "<tr><td style=\"padding:14px 16px;font-size:14px;line-height:1.7;\">"
                + "<strong>Order ID:</strong> #" + order.getId()
                + "<br><strong>Payment:</strong> " + esc(order.getPaymentMethod() != null ? order.getPaymentMethod() : "RAZORPAY")
                + "<br><strong>Order Time:</strong> " + order.getCreatedAt().format(fmt)
                + "<br><strong>Est. Delivery (30 min):</strong> " + order.getEstimatedDeliveryAt().format(fmt)
                + (!addr.isBlank() ? "<br><strong>Delivering to:</strong> " + esc(addr) : "")
                + "</td></tr></table>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\">" + rows + "</table>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin-top:12px;\">"
                + summaryLine("Subtotal", "&#8377;" + subtotal, false)
                + summaryLine("Delivery", delivery.compareTo(BigDecimal.ZERO) > 0 ? "&#8377;" + delivery : "Free", false)
                + summaryLine("Total", "&#8377;" + order.getTotal(), true)
                + "</table>"
                + button("Track your order", siteUrl + "/orders/" + order.getId())
                + "<p style=\"margin:0;\">We will let you know as soon as it is out for delivery.</p>";
        return layout("Your order #" + order.getId() + " is confirmed.", body, supportEmail);
    }

    public static String otpHtml(String fullName, String otp, String supportEmail) {
        String body = "<h2 style=\"margin:0 0 14px 0;color:" + MAROON + ";font-size:24px;\">Password Reset OTP</h2>"
                + "<p style=\"margin:0 0 14px 0;\">Hi <strong>" + esc(fullName) + "</strong>, use the 6-digit verification code below to reset your Zaika Foods password. It expires in 10 minutes.</p>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:" + CREAM + ";border-radius:8px;margin:20px 0;\">"
                + "<tr><td align=\"center\" style=\"padding:20px;font-size:32px;font-weight:bold;letter-spacing:8px;color:" + MAROON + ";\">" + esc(otp) + "</td></tr></table>"
                + "<p style=\"margin:0;color:" + MUTED + ";font-size:13px;\">If you did not request this, you can safely ignore this email.</p>";
        return layout("Your Zaika Foods password reset OTP is " + otp, body, supportEmail);
    }

    private static String summaryLine(String label, String value, boolean bold) {
        String st = bold ? "font-weight:bold;color:" + MAROON + ";font-size:16px;" : "font-size:14px;";
        return "<tr><td style=\"padding:4px 0;" + st + "\">" + label + "</td>"
                + "<td align=\"right\" style=\"padding:4px 0;" + st + "\">" + value + "</td></tr>";
    }
}
