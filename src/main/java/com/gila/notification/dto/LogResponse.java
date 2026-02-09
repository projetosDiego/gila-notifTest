package com.gila.notification.dto;

import com.gila.notification.domain.Category;
import com.gila.notification.domain.ChannelType;
import com.gila.notification.domain.NotificationLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogResponse {
    private Long id;
    private Category category;
    private String message;
    private ChannelType channelUsed;
    private String userName;
    private String userEmail;
    private String userPhone;
    private String timestamp;
    private boolean success;
    private String errorMessage;

    public static LogResponse fromEntity(NotificationLog log) {
        return LogResponse.builder()
                .id(log.getId())
                .category(log.getCategory())
                .message(log.getMessage())
                .channelUsed(log.getChannelUsed())
                .userName(log.getUser().getName())
                .userEmail(log.getUser().getEmail())
                .userPhone(log.getUser().getPhoneNumber())
                .timestamp(log.getTimestamp().toString())
                .success(log.isSuccess())
                .errorMessage(log.getErrorMessage())
                .build();
    }
}
