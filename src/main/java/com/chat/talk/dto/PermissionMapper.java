package com.chat.talk.dto;

import com.chat.talk.model.Permission;

public class PermissionMapper {

    public static PermissionDto toDTO(Permission permission) {
        PermissionDto dto = new PermissionDto();
        dto.setKey(permission.getKey());
        dto.setDisplayName(permission.getDisplayName());
        dto.setModel(permission.getModel());
        return dto;
    }
}
