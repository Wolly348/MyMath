package org.nagurnyi.mymath.dto;

import lombok.Data;
import org.nagurnyi.mymath.entity.Difficulty;

@Data
public class CreateCourseRequest {
    private Long teacherId;
    private Long topicId;
    private Difficulty difficulty;
}