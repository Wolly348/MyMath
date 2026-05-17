package org.nagurnyi.mymath.dto;

import lombok.Data;

@Data
public class CourseTestAnswerRequest {
    private Long questionId;
    private Long selectedAnswerOptionId;
}
