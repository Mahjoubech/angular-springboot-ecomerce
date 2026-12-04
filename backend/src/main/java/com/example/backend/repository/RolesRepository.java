package com.example.backend.repository;

import com.example.backend.model.entity.RolesEntity;
import com.example.backend.model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RolesRepository extends JpaRepository<RolesEntity, String> {
    Optional<RolesEntity> findByName(Role name);
}
