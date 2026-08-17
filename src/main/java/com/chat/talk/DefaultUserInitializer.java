package com.chat.talk;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.chat.talk.model.Permission;
import com.chat.talk.model.Role;
import com.chat.talk.model.User;
import com.chat.talk.repository.PermissionRepository;
import com.chat.talk.repository.RoleRepository;
import com.chat.talk.repository.UserRepository;

@Component
@Order(2)
public class DefaultUserInitializer {

    public static final String DEFAULT_USER_ROLE = "user";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner init() {
        return args -> {
            ensureDefaultUserRole();

            if (userRepository.count() == 0) {
                Role roleAdmin = roleRepository.findByName("admin");
                if (roleAdmin == null) {
                    roleAdmin = new Role();
                    roleAdmin.setName("admin");
                    List<Permission> permissions = permissionRepository.findAll();
                    roleAdmin.setPermissions(new HashSet<>(permissions));
                    roleAdmin = roleRepository.save(roleAdmin);
                }

                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin123"));
                adminUser.setRoles(new HashSet<>(Collections.singletonList(roleAdmin)));

                userRepository.save(adminUser);
            }
        };
    }

    /**
     * Every user who signs up through /api/auth/signup needs at least a baseline
     * role, otherwise they'd have zero granted authorities and be locked out of
     * every permission-gated endpoint (e.g. viewing their own message history).
     */
    private void ensureDefaultUserRole() {
        if (roleRepository.findByName(DEFAULT_USER_ROLE) != null) {
            return;
        }

        Role userRole = new Role();
        userRole.setName(DEFAULT_USER_ROLE);

        Set<Permission> permissions = new HashSet<>();
        addIfExists(permissions, "MESSAGE_VIEW");
        addIfExists(permissions, "MESSAGE_CREATE");
        userRole.setPermissions(permissions);

        roleRepository.save(userRole);
    }

    private void addIfExists(Set<Permission> permissions, String key) {
        Permission permission = permissionRepository.findByKey(key);
        if (permission != null) {
            permissions.add(permission);
        }
    }
}
