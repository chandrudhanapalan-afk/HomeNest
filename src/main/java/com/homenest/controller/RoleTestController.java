package com.homenest.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoleTestController {

    @GetMapping("/api/owner/test")
    public String ownerTest() {
        return "Owner access granted";
    }

    @GetMapping("/api/tenant/test")
    public String tenantTest() {
        return "Tenant access granted";
    }
}