package com.chat.talk.dto;

import java.util.stream.Collectors;

import com.chat.talk.model.Role;
import com.chat.talk.model.User;

public class UserMapper {

    public static UserDto toDTO(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setLastName(user.getLastName());
        dto.setFirstName(user.getFirstName());
        dto.setPhone(user.getPhone());
        dto.setEnabled(user.isEnabled());
        dto.setProfileImage(user.getProfileImage());
        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
        }
        return dto;
    }
}
