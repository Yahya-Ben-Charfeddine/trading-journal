package com.danzo.backend.setup;



import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/setups")
public class SetupController {
    private final SetupService setupService;

    public SetupController(SetupService setupService) {
        this.setupService = setupService;
    }

    @PostMapping
    public ResponseEntity<SetupResponse> setupCreation(
            @RequestBody @Valid CreateSetupRequest request,
            @AuthenticationPrincipal Jwt jwt
    ){
        Long userId = Long.valueOf(jwt.getSubject());
        SetupResponse response = setupService.create(userId,request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);

    }

    @GetMapping
    public ResponseEntity<List<SetupResponse>> listAccount (@AuthenticationPrincipal Jwt jwt){
        List<SetupResponse> responses = setupService.list(Long.valueOf(jwt.getSubject()));
        return new ResponseEntity<>(responses,HttpStatus.OK);
    }
}

