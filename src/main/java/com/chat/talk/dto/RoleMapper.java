package com.chat.talk.dto;

import java.util.Set;
import java.util.stream.Collectors;

import com.chat.talk.model.Role;

public class RoleMapper {

    public static RoleDto toDTO(Role role) {
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());

        Set<String> permissionKeys = role.getPermissions() == null
                ? Set.of()
                : role.getPermissions().stream().map(p -> p.getKey()).collect(Collectors.toSet());
        dto.setPermissions(permissionKeys);

        return dto;
    }
}
