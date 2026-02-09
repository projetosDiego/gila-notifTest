package com.gila.notification.strategy;

import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PushChannel implements NotificationChannel {

    @Override
    public void send(User user, String message) {
        log.info("[PUSH] Sending Push Notification to {}: {}", user.getName(), message);

        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Push notification sending interrupted", e);
        }
    }

    @Override
    public ChannelType getType() {
        return ChannelType.PUSH_NOTIFICATION;
    }
}
