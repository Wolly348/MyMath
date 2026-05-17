package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.CourseStatus;
import org.nagurnyi.mymath.entity.Difficulty;
import org.nagurnyi.mymath.entity.Topic;
import org.nagurnyi.mymath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByStatus(CourseStatus status);

    List<Course> findByTeacher(User teacher);

    List<Course> findByTopicAndDifficultyAndStatus(Topic topic, Difficulty difficulty, CourseStatus status);
}
