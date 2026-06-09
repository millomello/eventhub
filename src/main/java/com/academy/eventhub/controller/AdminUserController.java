package com.academy.eventhub.controller;

import com.academy.eventhub.dto.UserResponse;
import com.academy.eventhub.dto.UserRoleRequest;
import com.academy.eventhub.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin Users", description = "Administrative role management")
public class AdminUserController {

    private final UserService userService;

    @PutMapping("/{id}/role")
    @Operation(summary = "Update user role")
    public UserResponse updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UserRoleRequest request
    ) {
        return userService.updateUserRole(id, request);
    }

    @PatchMapping("/{id}/ban")
    @Operation(summary = "Ban user")
    public UserResponse banUser(@PathVariable Long id) {
        return userService.banUser(id);
    }

    @PatchMapping("/{id}/unban")
    @Operation(summary = "Unban user")
    public UserResponse unbanUser(@PathVariable Long id) {
        return userService.unbanUser(id);
    }
}
