package com.danzo.backend.user;

import com.danzo.backend.auth.UserResponse;
import com.danzo.backend.shared.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class UserController {
    private final UserRepo userRepo;

    public UserController(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/api/me")
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());
        User user = userRepo.findById(userId).orElseThrow(()->new UserNotFoundException());
        UserResponse response = new UserResponse(user.getId(),user.getEmail());
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
}
