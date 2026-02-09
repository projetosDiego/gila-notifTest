package com.gila.notification.strategy;

import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailChannel implements NotificationChannel {

    @Override
    public void send(User user, String message) {
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new IllegalArgumentException("User " + user.getId() + " has no email configured.");
        }

        log.info("[EMAIL] Sending Email to {}: {}", user.getEmail(), message);

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Email sending interrupted", e);
        }
    }

    @Override
    public ChannelType getType() {
        return ChannelType.EMAIL;
    }
}
