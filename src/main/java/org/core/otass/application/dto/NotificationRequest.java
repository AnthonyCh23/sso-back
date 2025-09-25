package org.core.otass.application.dto;

import lombok.Data;

@Data
public class NotificationRequest {
    private Integer epsId;
    private String userEmail;
    private String title;
    private String body;
}