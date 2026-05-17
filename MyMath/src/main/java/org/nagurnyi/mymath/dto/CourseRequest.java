package org.nagurnyi.mymath.dto;

import lombok.Data;
import org.nagurnyi.mymath.entity.Difficulty;

@Data
public class CourseRequest {
    private Long teacherId;
    private Long topicId;
    private Difficulty difficulty;
}
