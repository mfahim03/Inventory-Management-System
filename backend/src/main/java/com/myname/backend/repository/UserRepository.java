package com.myname.backend.repository;

import com.myname.backend.model.Role;
import com.myname.backend.model.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByRole(Role role);
    long countByDepartmentId(Long departmentId);
    List<User> findByDepartmentId(Long departmentId, Sort sort);
    List<User> findByRoleAndDepartmentIsNullAndEnabledTrue(Role role, Sort sort);
}
