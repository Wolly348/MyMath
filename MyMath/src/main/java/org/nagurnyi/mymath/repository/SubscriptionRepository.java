package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.Subscription;
import org.nagurnyi.mymath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUser(User user);

    List<Subscription> findByCourse(Course course);

    Optional<Subscription> findByUserAndCourse(User user, Course course);
}
