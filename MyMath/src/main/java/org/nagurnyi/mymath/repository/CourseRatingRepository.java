package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.CourseRating;
import org.nagurnyi.mymath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRatingRepository extends JpaRepository<CourseRating, Long> {

    List<CourseRating> findByCourse(Course course);

    Optional<CourseRating> findByUserAndCourse(User user, Course course);
}
