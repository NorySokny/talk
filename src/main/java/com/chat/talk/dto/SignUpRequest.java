package com.chat.talk.dto;

import io.micrometer.common.lang.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignUpRequest {
    @NotBlank @Size(min = 3, max = 15)
    private String username;
    
    @NotBlank @Size(max = 40) @Email
    private String email;
    
    @NotBlank @Size(min = 3, max = 15)
    private String password;

    @NotBlank @Size(min = 3, max = 15)
    private String firstName;

    @Nullable
    @Size(min = 3, max = 15)
    private String lastName;
    
    @Nullable
    @Size(min = 3, max = 15)
    private String phone;

    @Nullable
    private String profileImage;
}
