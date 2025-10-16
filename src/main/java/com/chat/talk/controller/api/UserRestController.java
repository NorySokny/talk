package com.chat.talk.controller.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        System.out.println(principal.getId());
        User user = userService.getById(principal.getId());
        UserDto dto = UserMapper.toDTO(user);
        return ResponseEntity.ok(dto);
    }
}
