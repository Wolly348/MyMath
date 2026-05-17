package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findByGradeLevelLessThanEqual(Integer gradeLevel);

    Optional<Topic> findByNameAndGradeLevel(String name, Integer gradeLevel);
}
