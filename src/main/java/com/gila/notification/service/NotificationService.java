package com.gila.notification.service;

import com.gila.notification.domain.Category;
import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.NotificationLog;
import com.gila.notification.domain.User;
import com.gila.notification.repository.NotificationLogRepository;
import com.gila.notification.repository.UserRepository;
import com.gila.notification.strategy.NotificationChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserRepository userRepository;
    private final NotificationLogRepository logRepository;
    private final List<NotificationChannel> channels;

    private Map<ChannelType, NotificationChannel> channelMap;

    @jakarta.annotation.PostConstruct
    public void initChannelMap() {
        channelMap = channels.stream()
                .collect(Collectors.toMap(NotificationChannel::getType, Function.identity()));
    }

    public void sendNotification(Category category, String message) {
        log.info("Processing notification for category: {}", category);

        List<User> subscribers = userRepository.findBySubscribedCategory(category);

        if (subscribers.isEmpty()) {
            throw new com.gila.notification.exception.NoSubscribersException(
                    "No subscribers found for category: " + category);
        }

        for (User user : subscribers) {
            notifyUser(user, category, message);
        }
    }

    private void notifyUser(User user, Category category, String message) {
        for (ChannelType channelType : user.getChannels()) {
            NotificationChannel channel = channelMap.get(channelType);
            if (channel != null) {
                boolean success = false;
                String errorMsg = null;
                try {
                    channel.send(user, message);
                    success = true;
                } catch (Exception e) {
                    log.error("Failed to send notification via {} to user {}: {}", channelType, user.getId(),
                            e.getMessage());
                    errorMsg = e.getMessage();
                } finally {
                    logNotification(user, category, message, channelType, success, errorMsg);
                }
            } else {
                log.warn("No strategy found for channel type: {}", channelType);
            }
        }
    }

    private void logNotification(User user, Category category, String message, ChannelType channelType, boolean success,
            String errorMsg) {
        NotificationLog logEntry = NotificationLog.builder()
                .user(user)
                .category(category)
                .message(message)
                .channelUsed(channelType)
                .success(success)
                .errorMessage(errorMsg)
                .build();
        logRepository.save(logEntry);
    }

    public List<NotificationLog> getAllLogs() {
        return logRepository.findAllByOrderByTimestampDesc();
    }
}
