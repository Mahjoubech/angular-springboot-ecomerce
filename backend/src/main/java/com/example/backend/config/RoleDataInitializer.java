package com.example.backend.config;

import com.example.backend.model.entity.RolesEntity;
import com.example.backend.model.enums.Role;
import com.example.backend.repository.RolesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleDataInitializer implements CommandLineRunner {
    private final RolesRepository rolesRepository;

    @Override
    public void run(String... args) {
        if (rolesRepository.findByName(Role.CLIENT).isEmpty()) {
            rolesRepository.save(RolesEntity.builder()
                    .name(Role.CLIENT)
                    .build());
        }
    }
}
