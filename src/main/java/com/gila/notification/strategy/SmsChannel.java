package com.gila.notification.strategy;

import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SmsChannel implements NotificationChannel {

    @Override
    public void send(User user, String message) {
        if (user.getPhoneNumber() == null || user.getPhoneNumber().isEmpty()) {
            throw new IllegalArgumentException("User " + user.getId() + " has no phone number configured for SMS.");
        }

        log.info("[SMS] Sending SMS to {}: {}", user.getPhoneNumber(), message);

        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("SMS sending interrupted", e);
        }
    }

    @Override
    public ChannelType getType() {
        return ChannelType.SMS;
    }
}
