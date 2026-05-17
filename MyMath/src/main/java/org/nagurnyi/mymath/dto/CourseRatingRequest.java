package org.nagurnyi.mymath.dto;

import lombok.Data;

@Data
public class CourseRatingRequest {
    private Long userId;
    private Long courseId;
    private Integer ratingValue;
}