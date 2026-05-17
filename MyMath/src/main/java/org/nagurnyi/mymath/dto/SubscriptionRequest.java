package org.nagurnyi.mymath.dto;

import lombok.Data;

@Data
public class SubscriptionRequest {
    private Long userId;
    private Long courseId;
}
