package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.Difficulty;
import org.nagurnyi.mymath.entity.PlacementQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementQuestionRepository extends JpaRepository<PlacementQuestion, Long> {

    List<PlacementQuestion> findByGradeLevelLessThanEqualAndDifficulty(
            Integer gradeLevel,
            Difficulty difficulty
    );
}
