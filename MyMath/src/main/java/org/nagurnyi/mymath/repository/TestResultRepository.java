package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.CourseBlock;
import org.nagurnyi.mymath.entity.TestResult;
import org.nagurnyi.mymath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findByUser(User user);

    List<TestResult> findByCourseBlock(CourseBlock courseBlock);

    List<TestResult> findByUserAndCourseBlock(User user, CourseBlock courseBlock);
}
