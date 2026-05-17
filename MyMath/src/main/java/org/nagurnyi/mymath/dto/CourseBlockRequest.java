package org.nagurnyi.mymath.dto;

import lombok.Data;
import org.nagurnyi.mymath.entity.BlockType;

@Data
public class CourseBlockRequest {
    private Long courseId;
    private String title;
    private BlockType blockType;
    private String content;
    private String imageData;
    private Integer position;
}
