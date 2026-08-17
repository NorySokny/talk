package com.chat.talk.controller.api;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chat.talk.dto.ApiResponse;
import com.chat.talk.dto.RoleDto;
import com.chat.talk.dto.RoleMapper;
import com.chat.talk.dto.RoleRequest;
import com.chat.talk.model.Role;
import com.chat.talk.service.RoleService;

@RestController
@RequestMapping("/api/roles")
public class RoleRestController {

    private final RoleService roleService;

    public RoleRestController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ROLE_CREATE')")
    public ResponseEntity<ApiResponse<RoleDto>> createRole(@RequestBody RoleRequest roleRequest) {
        Role createdRole = roleService.createRole(roleRequest);
        return ResponseEntity.ok(ApiResponse.success(RoleMapper.toDTO(createdRole)));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_VIEW')")
    public ResponseEntity<ApiResponse<Page<RoleDto>>> listRoles(@RequestParam int pageSize, @RequestParam int pageNumber) {
        return ResponseEntity.ok(ApiResponse.success(roleService.getRoles(pageSize, pageNumber).map(RoleMapper::toDTO)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_VIEW')")
    public ResponseEntity<ApiResponse<RoleDto>> getRoleById(@PathVariable Long id) {
        Role role = roleService.findById(id);
        if (role != null) {
            return ResponseEntity.ok(ApiResponse.success(RoleMapper.toDTO(role)));
        } else {
            return ResponseEntity.status(404).body(ApiResponse.error(404, "Role not found"));
        }
    }
}
