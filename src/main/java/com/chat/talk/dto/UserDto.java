package com.chat.talk.dto;

import java.util.Collection;

import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private boolean enabled;
    private String firstName;
    private String lastName;
    private String profileImage;
    private Collection<String> roles; // just names, not full objects
}
