package com.chat.talk.dto;

import java.util.List;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String password;
    private Boolean enabled;
    private List<Long> roleIds;
}
