package com.bank.bankmanagement.controller;

import com.bank.bankmanagement.dto.*;
import com.bank.bankmanagement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.bank.bankmanagement.dto.AdminDashboardResponse;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(
            @Valid @RequestBody RegisterRequest request) {

        return authService.register(request);
    }
    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return authService.getAllUsers();
    }

    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable Long id) {

        authService.deleteUser(id);

        return "User deleted successfully";
    }
    @PutMapping("/users/{id}/role")
    public String changeRole(
            @PathVariable Long id,
            @RequestBody ChangeRoleRequest request) {

        return authService.changeRole(id, request.getRole());
    }
    @GetMapping("/dashboard")
    public AdminDashboardResponse getDashboard() {

        return authService.getAdminDashboard();
    }
}