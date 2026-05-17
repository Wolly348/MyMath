package org.nagurnyi.mymath.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AnswerOptionViewResponse {
    private Long id;
    private String optionText;
    private Boolean correct;
}
