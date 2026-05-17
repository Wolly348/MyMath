package org.nagurnyi.mymath.dto;

import lombok.Data;

@Data
public class AnswerOptionRequest {
    private Long questionId;
    private String optionText;
    private Boolean isCorrect;
}
