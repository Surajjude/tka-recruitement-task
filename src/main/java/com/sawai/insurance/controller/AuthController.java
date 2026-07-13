package com.sawai.insurance.controller;

import com.sawai.insurance.entity.User;
import com.sawai.insurance.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if (username == null || password == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 400);
            error.put("message", "Username and password are required");
            return ResponseEntity.badRequest().body(error);
        }

        User user = userService.login(username, password);

        if (user == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 401);
            error.put("message", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", 200);
        response.put("message", "Login successful");
        response.put("token", user.getToken());
        response.put("role", user.getRole());
        response.put("username", user.getUsername());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String role = body.get("role");

        if (username == null || password == null || role == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 400);
            error.put("message", "Username, password, and role are required");
            return ResponseEntity.badRequest().body(error);
        }

        if (!role.equalsIgnoreCase("ADMIN") && !role.equalsIgnoreCase("AGENT")) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 400);
            error.put("message", "Role must be ADMIN or AGENT");
            return ResponseEntity.badRequest().body(error);
        }

        User user = userService.register(username, password, role);

        if (user == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 409);
            error.put("message", "Username already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", 201);
        response.put("message", "Registration successful. You can now login.");
        response.put("username", user.getUsername());
        response.put("role", user.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
