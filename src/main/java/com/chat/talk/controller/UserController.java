package com.chat.talk.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chat.talk.dto.ApiResponse;
import com.chat.talk.dto.UserCreateRequest;
import com.chat.talk.dto.UserDto;
import com.chat.talk.dto.UserMapper;
import com.chat.talk.dto.UserUpdateRequest;
import com.chat.talk.model.User;
import com.chat.talk.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("create")
    @PreAuthorize("hasAuthority('USER_CREATE')")
    public ResponseEntity<ApiResponse<UserDto>> create(@Valid @RequestBody UserCreateRequest request) {
        User savedUser = userService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(UserMapper.toDTO(savedUser)));
    }

    @PatchMapping("update/{id}")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    public ResponseEntity<ApiResponse<UserDto>> update(@RequestBody UserUpdateRequest user, @PathVariable Long id) {
        User updatedUser = userService.update(user, id);
        return ResponseEntity.ok(ApiResponse.success(UserMapper.toDTO(updatedUser)));
    }

    @GetMapping("index")
    @PreAuthorize("hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<Page<UserDto>>> getUsers(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(ApiResponse.success(userService.pageList(pageNumber, pageSize)));
    }
}
