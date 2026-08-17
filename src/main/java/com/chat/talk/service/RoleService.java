package com.chat.talk.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chat.talk.dto.RoleRequest;
import com.chat.talk.exception.ResourceNotFoundException;
import com.chat.talk.model.Permission;
import com.chat.talk.model.Role;
import com.chat.talk.repository.PermissionRepository;
import com.chat.talk.repository.RoleRepository;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    public Page<Role> getRoles(int pageSize, int pageNumber) {
        Pageable pageable = Pageable.ofSize(pageSize).withPage(pageNumber);
        return roleRepository.findAll(pageable);
    }

    public Role createRole(RoleRequest roleRequest) {
        Role role = new Role();
        role.setName(roleRequest.getName());

        Set<Permission> permissions = new HashSet<>();
        if (roleRequest.getPermissions() != null) {
            for (String key : roleRequest.getPermissions()) {
                Permission permission = permissionRepository.findByKey(key);
                if (permission == null) {
                    throw new ResourceNotFoundException("Permission not found: " + key);
                }
                permissions.add(permission);
            }
        }

        role.setPermissions(permissions);
        return roleRepository.save(role);
    }

    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }

    public Role save(Role role) {
        return roleRepository.save(role);
    }

    public void deleteById(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Role not found by id: " + id);
        }
        roleRepository.deleteById(id);
    }

    public Role findById(Long id) {
        Optional<Role> role = roleRepository.findById(id);
        return role.orElse(null);
    }

    public Page<Role> findAll(Pageable pageable) {
        return roleRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Role> findRolesByIds(List<Long> roleIds) {

        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }

        return roleRepository.findAllById(roleIds);
    }

}
