package com.chat.talk.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.chat.talk.dto.JwtAuthenticationResponse;
import com.chat.talk.dto.LoginRequest;
import com.chat.talk.dto.SignUpRequest;
import com.chat.talk.exception.ResourceAlreadyExistsException;
import com.chat.talk.model.User;
import com.chat.talk.utils.JwtUtil;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    private JwtUtil tokenProvider;
    private UserService userService;


    public JwtAuthenticationResponse signIn(LoginRequest loginRequest) {
        System.out.println("Login request received: " + loginRequest.getUsername());
        // Determine if login is by username or email
        String username = loginRequest.getUsername();
        System.out.println("Attempting login for user: " + username);
        User user = new User();
        Optional<User> userOptional = userService.findByUsername(username);
        if (userOptional.isPresent()) {
            user = userOptional.get();
            username = user.getUsername();
        } else {
            throw new AuthorizationDeniedException("Invalid username or password");
        }

        System.out.println("Attempting login for user: " + username);

        Authentication authentication = authenticate(username, loginRequest.getPassword());
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        String jwt = tokenProvider.generateToken(username);
        
        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        List<String> roles = userPrincipal.getAuthorities().stream().map(item -> item.getAuthority()).collect(Collectors.toList());
        
        return new JwtAuthenticationResponse(
            jwt,
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            roles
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
}
