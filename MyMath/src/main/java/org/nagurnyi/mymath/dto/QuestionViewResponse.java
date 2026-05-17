package org.nagurnyi.mymath.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class QuestionViewResponse {
    private Long id;
    private String questionText;
    private List<AnswerOptionViewResponse> options;
}
