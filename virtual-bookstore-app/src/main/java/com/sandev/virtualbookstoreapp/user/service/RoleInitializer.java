package com.sandev.virtualbookstoreapp.user.service;

import com.sandev.virtualbookstoreapp.common.Permission;
import com.sandev.virtualbookstoreapp.role.entity.Role;
import com.sandev.virtualbookstoreapp.role.repository.RoleRepository;
import com.sandev.virtualbookstoreapp.user.entity.RoleName;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@Order(1)
@RequiredArgsConstructor
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        createRoleIfNotExists(RoleName.ROLE_USER);
        createRoleIfNotExists(RoleName.ROLE_ADMIN);
    }

    private void createRoleIfNotExists(RoleName roleName) {
        if (!roleRepository.existsByRoleName(roleName.name())) {
            Role role = new Role();
            role.setRoleName(roleName.name());
            role.setCreatedBy("SYSTEM");

            // Assign permissions based on the role
            if (roleName == RoleName.ROLE_ADMIN) {
                role.setPermissionList(List.of(
                        Permission.BOOK_READ,
                        Permission.BOOK_WRITE,
                        Permission.BOOK_DELETE,
                        Permission.USER_MANAGE
                ));
            } else {
                role.setPermissionList(List.of(Permission.BOOK_READ));
            }

            roleRepository.save(role);
            System.out.println("Created role with permissions: " + roleName);
        }
    }
}

