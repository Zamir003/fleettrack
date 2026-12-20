package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.User;
import com.devlab.fleettrack.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // İlkin ADMIN-in artıq yaradılıb-yaradılmadığını yoxlamaq üçün (2.2)
    boolean existsByRole(Role role);
}
