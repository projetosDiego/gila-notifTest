package com.gila.notification.strategy;

import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.User;

public interface NotificationChannel {
    void send(User user, String message);
    ChannelType getType();
}
