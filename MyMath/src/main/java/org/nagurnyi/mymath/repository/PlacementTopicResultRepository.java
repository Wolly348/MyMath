package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.PlacementTestResult;
import org.nagurnyi.mymath.entity.PlacementTopicResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementTopicResultRepository extends JpaRepository<PlacementTopicResult, Long> {

    List<PlacementTopicResult> findByPlacementTestResult(PlacementTestResult placementTestResult);
}
