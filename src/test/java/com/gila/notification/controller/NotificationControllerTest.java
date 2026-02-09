package com.gila.notification.controller;

import com.gila.notification.domain.Category;
import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.NotificationLog;
import com.gila.notification.domain.User;
import com.gila.notification.dto.MessageRequest;
import com.gila.notification.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void sendMessage_shouldReturnOk_whenRequestIsValid() throws Exception {
        MessageRequest request = new MessageRequest();
        request.setCategory(Category.SPORTS);
        request.setMessage("Test message");

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Notification process triggered."));
    }

    @Test
    void sendMessage_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        // Create an invalid request (missing category and message)
        String invalidJson = "{}";

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getLogs_shouldReturnListOfLogs() throws Exception {
        User user = User.builder().name("Test User").email("test@example.com").build();
        NotificationLog log = NotificationLog.builder()
                .id(1L)
                .category(Category.SPORTS)
                .message("Test")
                .channelUsed(ChannelType.SMS)
                .user(user)
                .timestamp(LocalDateTime.now())
                .success(true)
                .build();

        when(notificationService.getAllLogs()).thenReturn(List.of(log));

        mockMvc.perform(get("/api/logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].category").value("SPORTS"))
                .andExpect(jsonPath("$[0].message").value("Test"));
    }
}
