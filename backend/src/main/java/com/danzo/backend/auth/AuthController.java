package com.danzo.backend.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    ResponseEntity<UserResponse> signUp(@RequestBody @Valid RegisterRequest request){
        UserResponse response = authService.register(request);
        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }
    @PostMapping("/login")
    ResponseEntity<LoginResponse> logIn(@RequestBody @Valid LoginRequest loginRequest){
        LoginResponse response = authService.login(loginRequest);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
}
