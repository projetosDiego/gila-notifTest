package com.gila.notification.service;

import com.gila.notification.domain.Category;
import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.NotificationLog;
import com.gila.notification.domain.User;
import com.gila.notification.repository.NotificationLogRepository;
import com.gila.notification.repository.UserRepository;
import com.gila.notification.strategy.NotificationChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationLogRepository logRepository;

    @Mock
    private NotificationChannel smsChannel;

    @Mock
    private NotificationChannel emailChannel;

    @InjectMocks
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        // Mock channel types
        lenient().when(smsChannel.getType()).thenReturn(ChannelType.SMS);
        lenient().when(emailChannel.getType()).thenReturn(ChannelType.EMAIL);

        // Inject strategies manually since @InjectMocks doesn't handle List injection +
        // @PostConstruct
        List<NotificationChannel> channels = List.of(smsChannel, emailChannel);
        notificationService = new NotificationService(userRepository, logRepository, channels);
        notificationService.initChannelMap();
    }

    @Test
    void sendNotification_shouldSendToSubscribedUsers() {
        // Arrange
        User user = User.builder()
                .id(1L)
                .name("Test User")
                .subscribedCategories(Set.of(Category.SPORTS))
                .channels(Set.of(ChannelType.SMS))
                .build();

        when(userRepository.findBySubscribedCategory(Category.SPORTS)).thenReturn(List.of(user));

        // Act
        notificationService.sendNotification(Category.SPORTS, "Goal!");

        // Assert
        verify(smsChannel, times(1)).send(user, "Goal!");
        verify(logRepository, times(1)).save(any(NotificationLog.class));
    }

    @Test
    void sendNotification_shouldHandleChannelFailure() {
        // Arrange
        User user = User.builder()
                .id(1L)
                .name("Test User")
                .subscribedCategories(Set.of(Category.SPORTS))
                .channels(Set.of(ChannelType.SMS, ChannelType.EMAIL))
                .build();

        when(userRepository.findBySubscribedCategory(Category.SPORTS)).thenReturn(List.of(user));
        doThrow(new RuntimeException("SMS Gateway Down")).when(smsChannel).send(any(), any());

        // Act
        notificationService.sendNotification(Category.SPORTS, "Goal!");

        // Assert
        verify(smsChannel, times(1)).send(user, "Goal!");
        verify(emailChannel, times(1)).send(user, "Goal!"); // Should still try Email

        // Verify logs: 1 failure (SMS), 1 success (Email)
        ArgumentCaptor<NotificationLog> logCaptor = ArgumentCaptor.forClass(NotificationLog.class);
        verify(logRepository, times(2)).save(logCaptor.capture());

        List<NotificationLog> capturedLogs = logCaptor.getAllValues();
        assertEquals(2, capturedLogs.size());
    }

    @Test
    void sendNotification_shouldThrowIfNoSubscribers() {
        // Arrange
        when(userRepository.findBySubscribedCategory(Category.SPORTS)).thenReturn(Collections.emptyList());

        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(
            com.gila.notification.exception.NoSubscribersException.class, 
            () -> notificationService.sendNotification(Category.SPORTS, "Goal!")
        );

        verify(smsChannel, never()).send(any(), any());
        verifyNoInteractions(logRepository);
    }
}
