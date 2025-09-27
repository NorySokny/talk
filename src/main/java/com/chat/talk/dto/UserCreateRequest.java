package com.chat.talk.dto;

import java.util.Collection;

import io.micrometer.common.lang.Nullable;
import lombok.Data;

@Data
public class UserCreateRequest {

    @Nullable
    private String username;
    private String password;

    private String email;
    private boolean enabled;
    private Collection<String> roles; // just names, not full objects
}
