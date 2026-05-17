package org.nagurnyi.mymath.dto;

import lombok.Data;

@Data
public class PlacementAnswerRequest {
    private Long placementQuestionId;
    private Long selectedAnswerOptionId;
}
