package com.gila.notification.integration;

import com.gila.notification.domain.Category;
import com.gila.notification.dto.MessageRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // Use a test profile if configured, or default
class NotificationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testFullNotificationFlow() throws Exception {
        // 1. Send a notification
        MessageRequest request = new MessageRequest();
        request.setCategory(Category.SPORTS);
        request.setMessage("Integration Test Message");

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // 2. Wait a bit for processing (since strategy calls sleep)
        // In a real test we might want to avoid sleep, but here it ensures simulated
        // latency is covered
        Thread.sleep(200);

        // 3. Verify logs are created (data.sql has seeded subscribers for SPORTS)
        mockMvc.perform(get("/api/logs"))
                .andExpect(status().isOk())
                // We expect at least some logs because data.sql seeded users
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                // Verify our specific message appears in the logs
                .andExpect(jsonPath("$[0].message").value("Integration Test Message"));
    }
}
