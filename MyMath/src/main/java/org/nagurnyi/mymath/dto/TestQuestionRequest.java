package org.nagurnyi.mymath.dto;

import lombok.Data;

import java.util.List;

@Data
public class TestQuestionRequest {
    private String questionText;
    private List<TestOptionRequest> options;
}