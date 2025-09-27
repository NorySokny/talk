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

import com.chat.talk.dto.UserDto;
import com.chat.talk.dto.UserUpdateRequest;
import com.chat.talk.model.User;
import com.chat.talk.service.UserService;




@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("create")
    @PreAuthorize("hasAuthority('USER_CREATE')")
    public ResponseEntity<User> create(@RequestBody User user) {
        User savedUser = userService.create(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    @PatchMapping("update/{id}")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    public ResponseEntity<?> update(@RequestBody UserUpdateRequest user, @PathVariable Long id) {
        User updatedUser = userService.update(user, id);
        return ResponseEntity.ok(updatedUser);
    }

    @GetMapping("index")
    @PreAuthorize("hasAuthority('USER_VIEW')")
    public ResponseEntity<Page<UserDto>> getUsers(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(userService.pageList(pageNumber, pageSize));
    }

    @GetMapping("/show")
    @PreAuthorize("hasAuthority('USER_READ')")
    public ResponseEntity<?> getMethodName() {
        System.out.println("Running");
        return ResponseEntity.ok("Hello");
    }
}
