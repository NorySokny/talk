package com.chat.talk.controller.api;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.talk.dto.ApiResponse;
import com.chat.talk.dto.PermissionDto;
import com.chat.talk.dto.PermissionMapper;
import com.chat.talk.model.PermissionService;

@RestController
@RequestMapping("/api/permissions")
public class PermissionRestController {

    private final PermissionService permissionService;

    public PermissionRestController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERMISSION_VIEW')")
    public ResponseEntity<ApiResponse<Set<PermissionDto>>> listPermissions() {
        Set<PermissionDto> permissions = permissionService.listPermissions().stream()
                .map(PermissionMapper::toDTO)
                .collect(Collectors.toSet());
        return ResponseEntity.ok(ApiResponse.success(permissions));
    }
}
