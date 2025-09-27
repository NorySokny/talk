package com.chat.talk.dto;

import java.util.Set;

import io.micrometer.common.lang.Nullable;
import lombok.Data;

@Data
public class RoleRequest {
    private String name;

    @Nullable
    private Set<String> permissions;
}
