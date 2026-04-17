package com.ecommerce.repository;

import com.ecommerce.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRoleType(RoleType roleType);
}