package com.sandev.virtualbookstoreapp.user.service;

import com.sandev.virtualbookstoreapp.role.entity.Role;
import com.sandev.virtualbookstoreapp.role.repository.RoleRepository;
import com.sandev.virtualbookstoreapp.user.entity.AccountStatus;
import com.sandev.virtualbookstoreapp.user.entity.RoleName;
import com.sandev.virtualbookstoreapp.user.entity.User;
import com.sandev.virtualbookstoreapp.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(2)
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional // Key: Unify the operation into the same transaction
    public void run(String... args) throws Exception {
        String adminEmail = "admin@gmail.com";
        boolean adminExists = userRepository.findByEmailIgnoreCase(adminEmail).isPresent();
        if (!adminExists) {
            // Fetch the managed Role reference within the current transaction
            Role adminRole = roleRepository.findByRoleName(RoleName.ROLE_ADMIN.name())
                    .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));

            User adminUser = new User();
            adminUser.setEmail(adminEmail);
            adminUser.setPassword(passwordEncoder.encode("Admin@123"));
            adminUser.setFirstName("Main");
            adminUser.setLastName("Admin");
            adminUser.setPhoneNumber("9384238825");
            adminUser.setAccountEnabled(true);
            adminUser.setAccountStatus(AccountStatus.ACTIVE);
            adminUser.setRoleList(List.of(adminRole)); // Now adminRole is managed, no exception will be thrown

            userRepository.save(adminUser);
            System.out.println("✅ Admin User created successfully");
        } else {
            System.out.println("ℹ️ Admin already exists");
        }
    }
}