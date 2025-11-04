package io.enouveau.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {
    
    public boolean sendSms(String recipient, String message) {
        // Simulated SMS sending
        // In production, integrate with Twilio, AWS SNS, etc.
        log.info("Sending SMS to {}: {}", recipient, message);
        
        try {
            Thread.sleep(100); // Simulate network delay
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}




