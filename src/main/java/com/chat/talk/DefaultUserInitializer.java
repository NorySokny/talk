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
            if (userRepository.count() == 0) {
                User adminUser = new User();
                Role roleAdmin = new Role();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin123"));

                if (roleRepository.count() == 0) {
                    roleAdmin = new Role();
                    roleAdmin.setName("admin");
                    List<Permission> permissons = permissionRepository.findAll();
                    Set<Permission> listPerms = new HashSet<>();
                    for (Permission per : permissons) {
                        listPerms.add(per);
                    }
                    roleAdmin.setPermissions(listPerms);
                    roleRepository.save(roleAdmin);
                }

                adminUser.setRoles(new HashSet<>(
                    Collections.singletonList(roleAdmin)
                ));
                
                userRepository.save(adminUser);
            }
        };
    }
}