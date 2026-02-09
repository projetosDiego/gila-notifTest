package com.gila.notification.strategy;

import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PushChannelTest {

    private PushChannel pushChannel;

    @BeforeEach
    void setUp() {
        pushChannel = new PushChannel();
    }

    @Test
    void getType_shouldReturnPushNotification() {
        assertEquals(ChannelType.PUSH_NOTIFICATION, pushChannel.getType());
    }

    @Test
    void send_shouldSucceedForAnyUser() {
        User user = User.builder()
                .id(1L)
                .name("Test User")
                .build();

        assertDoesNotThrow(() -> pushChannel.send(user, "Test Message"));
    }
}
