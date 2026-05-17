package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.PlacementTestResult;
import org.nagurnyi.mymath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementTestResultRepository extends JpaRepository<PlacementTestResult, Long> {

    List<PlacementTestResult> findByUserOrderByCompletedAtDesc(User user);
}
