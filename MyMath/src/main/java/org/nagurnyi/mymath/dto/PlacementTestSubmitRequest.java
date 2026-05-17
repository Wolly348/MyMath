package org.nagurnyi.mymath.dto;

import lombok.Data;
import org.nagurnyi.mymath.entity.Difficulty;

import java.util.List;

@Data
public class PlacementTestSubmitRequest {
    private Long userId;
    private Integer gradeLevel;
    private Difficulty difficulty;
    private List<PlacementAnswerRequest> answers;
}
