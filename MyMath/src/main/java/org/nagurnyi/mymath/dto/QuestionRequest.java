package org.nagurnyi.mymath.dto;

import lombok.Data;

@Data
public class QuestionRequest {
    private Long courseBlockId;
    private String questionText;
}
