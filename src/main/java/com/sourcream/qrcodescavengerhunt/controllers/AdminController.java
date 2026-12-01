package com.sourcream.qrcodescavengerhunt.controllers;

import com.sourcream.qrcodescavengerhunt.domain.dto.RoleUpdateRequest;
import com.sourcream.qrcodescavengerhunt.domain.dto.UserDto;
import com.sourcream.qrcodescavengerhunt.services.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<?> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/events")
    public ResponseEntity<?> searchEvents(@RequestParam(required = false) String search, Pageable pageable) {
        return ResponseEntity.ok(adminService.searchEvents(search, pageable));
    }

    @GetMapping("/users")
    public ResponseEntity<?> searchUsers(@RequestParam(required = false) String search, Pageable pageable) {
        return ResponseEntity.ok(adminService.searchUsers(search, pageable));
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long userId, @Valid @RequestBody RoleUpdateRequest request) {
        UserDto updatedUser = adminService.updateUserRole(userId, request.role());
        return ResponseEntity.ok(updatedUser);
    }
}
