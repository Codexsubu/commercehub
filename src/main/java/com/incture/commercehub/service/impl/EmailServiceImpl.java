package com.incture.commercehub.service.impl;

import com.incture.commercehub.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j         
@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void sendOrderConfirmation(String email, Long orderId, Double totalAmount) {
        try {
            log.info("Sending order confirmation email to: {} for orderId: {}", email, orderId); 

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Order Confirmation - CommerceHub #" + orderId);
            message.setText("Dear Customer,\n\n"
                    + "Your order has been placed successfully!\n\n"
                    + "Order Details:\n"
                    + "Order ID     : #" + orderId + "\n"
                    + "Total Amount : Rs." + totalAmount + "\n"
                    + "Status       : PLACED\n\n"
                    + "Thank you for shopping with CommerceHub!\n\n"
                    + "Regards,\n"
                    + "CommerceHub Team");

            mailSender.send(message);
            log.info("Order confirmation email sent successfully to: {}", email); 

        } catch (Exception e) {
            log.error("Failed to send email to: {} | Error: {}", email, e.getMessage()); 
        }
    }
}