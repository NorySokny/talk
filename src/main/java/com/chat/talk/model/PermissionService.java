package com.chat.talk.model;

import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chat.talk.repository.PermissionRepository;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    private static final Set<String> STANDARD_ACTIONS = Set.of(
        "CREATE", "EDIT", "UPDATE", "DELETE", "VIEW", "READ"
    );

    public Set<Permission> listPermissions() {
        return Set.copyOf(permissionRepository.findAll());
    }

    @Transactional
    public void generatePermissionsForModel(String modelName) {
        for (String action : STANDARD_ACTIONS) {
            String key = modelName.toUpperCase() + "_" + action;
            if (!permissionRepository.existsByKey(key)) {
                Permission permission = new Permission();
                permission.setKey(key);
                permission.setModel(modelName.toUpperCase());
                permission.setDisplayName(action.charAt(0) + action.substring(1).toLowerCase());
                permissionRepository.save(permission);
            }
        }
    }
}
