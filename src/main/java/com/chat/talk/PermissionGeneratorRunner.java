package com.chat.talk;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.chat.talk.model.PermissionService;

@Component
@Order(1)
public class PermissionGeneratorRunner implements CommandLineRunner {

    private final PermissionService permissionService;

    public PermissionGeneratorRunner(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @Override
    public void run(String... args) throws Exception {
        String[] models = {"USER", "ROLE", "PERMISSION", "CHAT", "MESSAGE"};
        for (String model : models) {
            permissionService.generatePermissionsForModel(model);
            System.out.println("Permissions generated for model: " + model);
        }
    }
}
