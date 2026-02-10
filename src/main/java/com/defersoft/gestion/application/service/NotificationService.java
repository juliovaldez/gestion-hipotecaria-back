package com.defersoft.gestion.application.service;

import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.NotificationJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationJpaRepository notificationRepository;
    
    @Transactional
    public NotificationEntity createNotification(Long userId, String type, String title, String message) {
        NotificationEntity notification = NotificationEntity.builder()
                .userId(userId)
                .notificationType(type)
                .channel("BOTH")
                .title(title)
                .message(message)
                .isRead(false)
                .emailSent(false)
                .build();
        
        notification = notificationRepository.save(notification);
        log.info("Notification created for user {}: {}", userId, title);
        
        return notification;
    }
    
    @Transactional(readOnly = true)
    public List<NotificationEntity> getNotificationsByUser(Long userId) {
        return notificationRepository.findAllByUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(userId);
    }
    
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalseAndDeletedAtIsNull(userId);
    }
    
    @Transactional
    public void markAsRead(Long id) {
        NotificationEntity notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        notification.setIsRead(true);
        notification.setReadAt(LocalDateTime.now());
        notificationRepository.save(notification);
        
        log.info("Notification marked as read: {}", id);
    }
}
