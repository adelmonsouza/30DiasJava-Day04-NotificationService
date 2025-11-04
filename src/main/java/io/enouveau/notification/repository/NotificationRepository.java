package io.enouveau.notification.repository;

import io.enouveau.notification.model.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    
    Page<Notification> findByUserId(String userId, Pageable pageable);
    
    Page<Notification> findByUserIdAndStatus(String userId, String status, Pageable pageable);
    
    Page<Notification> findByStatus(String status, Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE n.status = 'PENDING' AND n.retryCount < 3 ORDER BY n.createdAt ASC")
    List<Notification> findPendingNotificationsForRetry();
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.userId = :userId AND n.status = :status")
    Long countByUserIdAndStatus(@Param("userId") String userId, @Param("status") String status);
}




