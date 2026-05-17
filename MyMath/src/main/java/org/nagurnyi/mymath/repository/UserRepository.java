package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.Role;
import org.nagurnyi.mymath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    List<User> findByRoleAndApproved(Role role, boolean approved);
}
