package com.example.smartComplaint.config;
import com.example.smartComplaint.entity.Role;
import com.example.smartComplaint.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            createRoleIfNotExists(roleRepository, "ADMIN");
            createRoleIfNotExists(roleRepository, "USER");
            createRoleIfNotExists(roleRepository, "STAFF");
        };
    }

    private void createRoleIfNotExists(RoleRepository repo, String roleName) {
        repo.findByName(roleName).orElseGet(() -> {
            Role role = new Role();
            role.setName(roleName);
            return repo.save(role);
        });
    }
}
