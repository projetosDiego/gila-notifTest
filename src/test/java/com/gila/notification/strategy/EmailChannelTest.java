package com.gila.notification.strategy;

import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailChannelTest {

    private EmailChannel emailChannel;

    @BeforeEach
    void setUp() {
        emailChannel = new EmailChannel();
    }

    @Test
    void getType_shouldReturnEmail() {
        assertEquals(ChannelType.EMAIL, emailChannel.getType());
    }

    @Test
    void send_shouldSucceedWhenEmailIsPresent() {
        User user = User.builder()
                .id(1L)
                .name("Test User")
                .email("test@example.com")
                .build();

        assertDoesNotThrow(() -> emailChannel.send(user, "Test Message"));
    }

    @Test
    void send_shouldThrowExceptionWhenEmailIsNull() {
        User user = User.builder()
                .id(1L)
                .name("Test User")
                .email(null)
                .build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> emailChannel.send(user, "Test"));
        assertTrue(exception.getMessage().contains("no email"));
    }
}
