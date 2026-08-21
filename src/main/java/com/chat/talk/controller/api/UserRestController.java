package com.chat.talk.controller.api;

import java.util.List;

import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.talk.dto.ApiResponse;
import com.chat.talk.dto.UserDto;
import com.chat.talk.dto.UserMapper;
import com.chat.talk.model.User;
import com.chat.talk.service.CustomUserPrincipal;
import com.chat.talk.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    @Autowired
    private UserService userService;

    // Self-service endpoint: any authenticated user may view their own profile,
    // so this is gated by authentication only, not a specific granted authority.
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getMe(Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        User user = userService.getById(principal.getId());
        UserDto dto = UserMapper.toDTO(user);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserDto>>> index() {
        Page<UserDto> users = userService.pageList(0, 10);
        return ResponseEntity.ok(ApiResponse.success(users));
    }
}
