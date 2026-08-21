package com.chat.talk.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.chat.talk.dto.JwtAuthenticationResponse;
import com.chat.talk.dto.LoginRequest;
import com.chat.talk.dto.SignUpRequest;
import com.chat.talk.dto.TokenRefreshResponse;
import com.chat.talk.exception.ResourceAlreadyExistsException;
import com.chat.talk.model.RefreshToken;
import com.chat.talk.model.User;
import com.chat.talk.utils.JwtUtil;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@AllArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil tokenProvider;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    public JwtAuthenticationResponse signIn(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        log.debug("Attempting login for user: {}", username);

        Authentication authentication = authenticate(username, loginRequest.getPassword());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + username));

        String accessToken = tokenProvider.generateAccessToken(username);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toList());

        return new JwtAuthenticationResponse(
            accessToken,
            refreshToken.getToken(),
            user.getFirstName(),
            user.getLastName(),
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            roles,
            user.getProfileImage()
        );
    }

    public Authentication authenticate(String username, String password) {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(username, password);
        return authenticationManager.authenticate(usernamePasswordAuthenticationToken);
    }

    public boolean signUp(SignUpRequest signUpRequest) {
        if (userService.existsByUsername(signUpRequest.getUsername())) {
            throw new ResourceAlreadyExistsException("User already exists with this username!");
        }

        if (userService.existsByEmail(signUpRequest.getEmail())) {
            throw new ResourceAlreadyExistsException("User already exists with this email!");
        }

        userService.createUser(signUpRequest);
        return true;
    }

    public TokenRefreshResponse refreshToken(String requestRefreshToken) {
        RefreshToken existing = refreshTokenService.verify(requestRefreshToken);
        User user = existing.getUser();
        RefreshToken rotated = refreshTokenService.rotate(existing);
        String accessToken = tokenProvider.generateAccessToken(user.getUsername());
        return new TokenRefreshResponse(accessToken, rotated.getToken());
    }

    public void logout(String refreshToken) {
        refreshTokenService.revokeByToken(refreshToken);
    }
}
