package com.chat.talk.dto;

import io.micrometer.common.lang.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignUpRequest {
    @NotBlank @Size(min = 3, max = 30)
    private String username;

    @NotBlank @Size(max = 100) @Email
    private String email;

    @NotBlank @Size(min = 8, max = 72)
    private String password;

    @NotBlank @Size(min = 1, max = 50)
    private String firstName;

    @Nullable
    @Size(max = 50)
    private String lastName;

    @Nullable
    @Size(max = 20)
    private String phone;

    @Nullable
    private String profileImage;
}
