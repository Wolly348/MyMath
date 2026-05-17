package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.CourseBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseBlockRepository extends JpaRepository<CourseBlock, Long> {

    List<CourseBlock> findByCourseOrderByPositionAsc(Course course);
}
