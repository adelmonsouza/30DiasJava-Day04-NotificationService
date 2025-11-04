package io.enouveau.notification.service;

import io.enouveau.notification.exception.ResourceNotFoundException;
import io.enouveau.notification.model.dto.NotificationRequest;
import io.enouveau.notification.model.dto.NotificationResponse;
import io.enouveau.notification.model.entity.Notification;
import io.enouveau.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final RabbitTemplate rabbitTemplate;
    
    @Value("${notification.exchange:notification.exchange}")
    private String exchange;
    
    @Value("${notification.routing-key:notification.send}")
    private String routingKey;
    
    @Transactional
    public NotificationResponse createNotification(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setType(request.getType());
        notification.setSubject(request.getSubject());
        notification.setMessage(request.getMessage());
        notification.setRecipient(request.getRecipient());
        notification.setStatus("PENDING");
        
        Notification saved = notificationRepository.save(notification);
        
        // Publish event to RabbitMQ
        publishNotificationEvent(saved);
        
        return toResponse(saved);
    }
    
    private void publishNotificationEvent(Notification notification) {
        try {
            var event = new io.enouveau.notification.model.event.NotificationEvent(
                notification.getUserId(),
                notification.getType(),
                notification.getSubject(),
                notification.getMessage(),
                notification.getRecipient(),
                notification.getCreatedAt(),
                notification.getId().toString()
            );
            
            rabbitTemplate.convertAndSend(exchange, routingKey, event);
            log.info("Published notification event for notification ID: {}", notification.getId());
        } catch (Exception e) {
            log.error("Failed to publish notification event: {}", e.getMessage());
            // Notification is saved, but event publishing failed
            // This can be handled by a retry mechanism
        }
    }
    
    @Transactional(readOnly = true)
    public NotificationResponse getNotification(UUID id) {
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", id.toString()));
        return toResponse(notification);
    }
    
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotificationsByUser(String userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable)
            .map(this::toResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotificationsByStatus(String status, Pageable pageable) {
        return notificationRepository.findByStatus(status, pageable)
            .map(this::toResponse);
    }
    
    @Transactional
    public NotificationResponse updateStatus(UUID id, String status) {
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", id.toString()));
        
        notification.setStatus(status);
        
        if ("SENT".equals(status)) {
            notification.setSentAt(java.time.OffsetDateTime.now());
        } else if ("DELIVERED".equals(status)) {
            notification.setDeliveredAt(java.time.OffsetDateTime.now());
        }
        
        Notification saved = notificationRepository.save(notification);
        return toResponse(saved);
    }
    
    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
            notification.getId(),
            notification.getUserId(),
            notification.getType(),
            notification.getStatus(),
            notification.getSubject(),
            notification.getMessage(),
            notification.getRecipient(),
            notification.getCreatedAt(),
            notification.getSentAt(),
            notification.getDeliveredAt(),
            notification.getErrorMessage(),
            notification.getRetryCount()
        );
    }
}




