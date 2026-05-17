package org.nagurnyi.mymath.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlacementAnswerOptionResponse {

    private Long id;
    private String optionText;
}
