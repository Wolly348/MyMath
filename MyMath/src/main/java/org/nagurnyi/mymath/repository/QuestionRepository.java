package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.CourseBlock;
import org.nagurnyi.mymath.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByCourseBlock(CourseBlock courseBlock);
}
