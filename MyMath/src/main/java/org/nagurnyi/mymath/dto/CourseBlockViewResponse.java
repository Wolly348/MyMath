package org.nagurnyi.mymath.dto;

import lombok.Builder;
import lombok.Data;
import org.nagurnyi.mymath.entity.BlockType;

import java.util.List;

@Data
@Builder
public class CourseBlockViewResponse {
    private Long id;
    private String title;
    private BlockType blockType;
    private String content;
    private String imageData;
    private Integer position;
    private List<QuestionViewResponse> questions;
}
