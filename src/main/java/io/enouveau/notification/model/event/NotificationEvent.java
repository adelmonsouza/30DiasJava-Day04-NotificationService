package io.enouveau.notification.model.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent implements Serializable {
    
    private String userId;
    private String type;
    private String subject;
    private String message;
    private String recipient;
    private OffsetDateTime timestamp = OffsetDateTime.now();
    private String eventId; // For idempotency
}




