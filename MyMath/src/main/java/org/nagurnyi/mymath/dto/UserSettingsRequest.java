package org.nagurnyi.mymath.dto;

import lombok.Data;

@Data
public class UserSettingsRequest {
    private Long userId;
    private String name;
    private String email;
    private String oldPassword;
    private String newPassword;
    private String avatarData;
}
