package org.nagurnyi.mymath.dto;

import lombok.Builder;
import lombok.Data;
import org.nagurnyi.mymath.entity.Difficulty;

import java.util.List;

@Data
@Builder
public class PlacementQuestionResponse {

    private Long id;
    private String questionText;
    private Difficulty difficulty;
    private Integer gradeLevel;
    private String topicName;
    private List<PlacementAnswerOptionResponse> options;
}
