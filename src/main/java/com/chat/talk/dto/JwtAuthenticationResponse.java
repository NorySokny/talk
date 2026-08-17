package com.chat.talk.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class JwtAuthenticationResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String profileUrlString;
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private List<String> roles;

    public JwtAuthenticationResponse(String accessToken, String refreshToken, String firstName, String lastName, Long id, String username, String email, List<String> roles, String profile) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;
        this.profileUrlString = profile;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.roles = roles;
    }
}