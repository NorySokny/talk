package com.chat.talk.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.talk.dto.UserDto;
import com.chat.talk.service.CustomUserPrincipal;
import com.chat.talk.service.UserService;


@RestController
@RequestMapping("/api/users")
public class UserRestController {


    private UserService userService;

    // @GetMapping("/profile")
    // public ResponseEntity<?> getMethodName(@RequestParam String param) {
    //     return ResponseEntity.ok(userService.getProfile());
    // }

    // @GetMapping("/me")
    // @PreAuthorize("hasAuthority('USER_READ')")
    // public ResponseEntity<?> getMe(Authentication authentication) {
    //     System.out.println("OK");
    //     return ResponseEntity.ok(authentication.getPrincipal());
    // }
    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe(Authentication authentication) {
        CustomUserPrincipal user = (CustomUserPrincipal) authentication.getPrincipal();

        UserDto dto = new UserDto();
        dto.setUsername(user.getUsername());
        return ResponseEntity.ok(dto);
    }
}
