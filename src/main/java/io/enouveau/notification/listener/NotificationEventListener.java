package io.enouveau.notification.listener;

import io.enouveau.notification.model.entity.Notification;
import io.enouveau.notification.model.event.NotificationEvent;
import io.enouveau.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventListener {
    
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final SmsService smsService;
    private final PushService pushService;
    
    @RabbitListener(queues = "${notification.queue:notification.send.queue}")
    @Transactional
    public void handleNotificationEvent(NotificationEvent event) {
        log.info("Received notification event: {}", event.getEventId());
        
        try {
            // Find notification by event ID
            Notification notification = notificationRepository.findById(UUID.fromString(event.getEventId()))
                .orElseThrow(() -> new RuntimeException("Notification not found: " + event.getEventId()));
            
            // Send notification based on type
            boolean sent = switch (notification.getType()) {
                case "EMAIL" -> emailService.sendEmail(
                    notification.getRecipient(),
                    notification.getSubject(),
                    notification.getMessage()
                );
                case "SMS" -> smsService.sendSms(
                    notification.getRecipient(),
                    notification.getMessage()
                );
                case "PUSH" -> pushService.sendPush(
                    notification.getUserId(),
                    notification.getSubject(),
                    notification.getMessage()
                );
                default -> {
                    log.warn("Unknown notification type: {}", notification.getType());
                    yield false;
                }
            };
            
            if (sent) {
                notification.setStatus("SENT");
                notification.setSentAt(OffsetDateTime.now());
                log.info("Notification {} sent successfully", notification.getId());
            } else {
                notification.setStatus("FAILED");
                notification.setErrorMessage("Failed to send notification");
                notification.setRetryCount(notification.getRetryCount() + 1);
                log.error("Failed to send notification {}", notification.getId());
            }
            
            notificationRepository.save(notification);
            
        } catch (Exception e) {
            log.error("Error processing notification event: {}", e.getMessage(), e);
            // Update notification status to FAILED
            try {
                Notification notification = notificationRepository.findById(UUID.fromString(event.getEventId()))
                    .orElse(null);
                if (notification != null) {
                    notification.setStatus("FAILED");
                    notification.setErrorMessage(e.getMessage());
                    notification.setRetryCount(notification.getRetryCount() + 1);
                    notificationRepository.save(notification);
                }
            } catch (Exception ex) {
                log.error("Error updating notification status: {}", ex.getMessage());
            }
        }
    }
}




