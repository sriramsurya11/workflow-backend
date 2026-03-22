package com.example.myproject.Controller;

import com.example.myproject.Model.Login;
import com.example.myproject.Service.AuthService;
import com.example.myproject.dto.RegisterRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Login login) {
        String token = authService.login(
                login.getUsername(), login.getPassword());

        if (token == null) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        return ResponseEntity.ok(token); // ✅ Returns JWT token
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        String result = authService.register(request);

        if (result.equals("USERNAME_TAKEN")) {
            return ResponseEntity.status(409).body("Username already taken");
        }

        return ResponseEntity.status(201).body("User registered successfully");
    }
}
