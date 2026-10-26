package com.bank.bankmanagement.service;

import com.bank.bankmanagement.dto.AdminDashboardResponse;
import com.bank.bankmanagement.dto.LoginRequest;
import com.bank.bankmanagement.dto.LoginResponse;
import com.bank.bankmanagement.dto.RegisterRequest;
import com.bank.bankmanagement.dto.UserResponse;
import com.bank.bankmanagement.entity.User;
import com.bank.bankmanagement.repository.AccountRepository;
import com.bank.bankmanagement.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final JwtService jwtService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public AuthService(
            UserRepository userRepository,
            AccountRepository accountRepository,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.jwtService = jwtService;
    }

    public String register(RegisterRequest request) {

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole("USER");

        userRepository.save(user);

        return "User registered successfully";
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("Invalid username or password"));

        boolean passwordMatches =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword()
                );

        if (!passwordMatches) {
            throw new RuntimeException("Invalid username or password");
        }

        String token =
                jwtService.generateToken(
                        user.getUsername(),
                        user.getRole()
                );

        return new LoginResponse(token);
    }

    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getUsername(),
                        user.getRole()
                ))
                .toList();
    }

    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        userRepository.delete(user);
    }

    public String changeRole(Long id, String role) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!role.equals("USER") && !role.equals("ADMIN")) {
            throw new RuntimeException("Invalid role");
        }

        user.setRole(role);
        userRepository.save(user);

        return "Role updated successfully";
    }

    public AdminDashboardResponse getAdminDashboard() {

        long totalUsers = userRepository.count();

        long totalAccounts = accountRepository.count();

        BigDecimal totalBalance = accountRepository.findAll()
                .stream()
                .map(account -> account.getBalance())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AdminDashboardResponse(
                totalUsers,
                totalAccounts,
                totalBalance
        );
    }
}