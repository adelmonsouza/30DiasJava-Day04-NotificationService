package io.enouveau.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    
    public boolean sendEmail(String recipient, String subject, String message) {
        // Simulated email sending
        // In production, integrate with SendGrid, AWS SES, etc.
        log.info("Sending EMAIL to {}: Subject: {}, Message: {}", recipient, subject, message);
        
        // Simulate async processing
        try {
            Thread.sleep(100); // Simulate network delay
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}




