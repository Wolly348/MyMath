package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.PlacementAnswerOption;
import org.nagurnyi.mymath.entity.PlacementQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementAnswerOptionRepository extends JpaRepository<PlacementAnswerOption, Long> {

    List<PlacementAnswerOption> findByPlacementQuestion(PlacementQuestion placementQuestion);
}
