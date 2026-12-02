package com.sandev.virtualbookstoreapp.user.service;



import com.sandev.virtualbookstoreapp.role.entity.Role;
import com.sandev.virtualbookstoreapp.role.repository.RoleRepository;
import com.sandev.virtualbookstoreapp.user.entity.RoleName;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        createRoleIfNotExists(RoleName.ROLE_USER);
        createRoleIfNotExists(RoleName.ROLE_ADMIN);
    }

    private void createRoleIfNotExists(RoleName roleName) {
        if (!roleRepository.existsByRoleName(roleName.name())) {
            Role role = new Role();
            role.setRoleName(roleName.name());
            role.setCreatedBy("SYSTEM");
            roleRepository.save(role);

            System.out.println("Created role: " + roleName);
        } else {
            System.out.println("Role already exists: " + roleName);
        }
    }
}

