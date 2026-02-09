package com.gila.notification.strategy;

import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmsChannelTest {

    private SmsChannel smsChannel;

    @BeforeEach
    void setUp() {
        smsChannel = new SmsChannel();
    }

    @Test
    void getType_shouldReturnSms() {
        assertEquals(ChannelType.SMS, smsChannel.getType());
    }

    @Test
    void send_shouldSucceedWhenPhoneNumberIsPresent() {
        User user = User.builder()
                .id(1L)
                .name("Test User")
                .phoneNumber("1234567890")
                .build();

        assertDoesNotThrow(() -> smsChannel.send(user, "Test Message"));
    }

    @Test
    void send_shouldThrowExceptionWhenPhoneNumberIsNull() {
        User user = User.builder()
                .id(1L)
                .name("Test User")
                .phoneNumber(null)
                .build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> smsChannel.send(user, "Test"));
        assertTrue(exception.getMessage().contains("no phone number"));
    }
}
