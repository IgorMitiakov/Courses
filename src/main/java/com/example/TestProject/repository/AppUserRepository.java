package com.example.TestProject.repository;

import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    List<AppUser> findByRoleOrderByFullNameAsc(UserRole role);
}
