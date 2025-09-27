package com.chat.talk.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<?> createRole(@RequestBody RoleRequest roleRequest) {
        Role createdRole = roleService.createRole(roleRequest);
        return ResponseEntity.ok(createdRole);
    }
    
    @GetMapping
    public ResponseEntity<?> getMethodName(@RequestParam int pageSize, @RequestParam int pageNumber) {
        return ResponseEntity.ok(roleService.getRoles(pageSize, pageNumber));
    }
    
    // Define your endpoints here
    @GetMapping("/{id}")
    public ResponseEntity<?> getRoleById(@PathVariable Long id) {
        Role role = roleService.findById(id);
        if (role != null) {
            return ResponseEntity.ok(role);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
