package org.nagurnyi.mymath.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.nagurnyi.mymath.entity.CourseStatus;
import org.nagurnyi.mymath.entity.Difficulty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherCourseDetailsResponse {
    private Long id;

    private String topicName;
    private Integer gradeLevel;
    private Difficulty difficulty;
    private CourseStatus status;

    private String teacherName;
    private String teacherEmail;
    private String teacherAvatar;

    private Double averageRating;
}
