package org.nagurnyi.mymath.dto;

import lombok.Data;

import java.util.List;

@Data
public class CourseTestSubmitRequest {
    private Long userId;
    private Long courseBlockId;
    private List<CourseTestAnswerRequest> answers;
}
