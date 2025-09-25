package org.core.otass.application.dto;

import lombok.Data;

@Data
public class GrabarFcmTokenDTO {
    private Integer epsId;
    private Integer userId;
    private String fcmToken;
}
