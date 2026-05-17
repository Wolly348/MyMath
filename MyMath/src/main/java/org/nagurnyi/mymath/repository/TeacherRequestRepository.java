package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.TeacherRequest;
import org.nagurnyi.mymath.entity.TeacherRequestStatus;
import org.nagurnyi.mymath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRequestRepository extends JpaRepository<TeacherRequest, Long> {

    List<TeacherRequest> findByStatus(TeacherRequestStatus status);

    List<TeacherRequest> findByUser(User user);

    Optional<TeacherRequest> findByUserAndStatus(User user, TeacherRequestStatus status);
}