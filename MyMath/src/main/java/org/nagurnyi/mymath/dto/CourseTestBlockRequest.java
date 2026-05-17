package org.nagurnyi.mymath.dto;

import lombok.Data;

import java.util.List;

@Data
public class CourseTestBlockRequest {
    private Long courseId;
    private String title;
    private List<TestQuestionRequest> questions;
}
