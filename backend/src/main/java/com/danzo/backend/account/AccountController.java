package com.danzo.backend.account;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> accountCreation(
            @RequestBody @Valid CreateAccountRequest request,
            @AuthenticationPrincipal Jwt jwt
    ){
        Long userId = Long.valueOf(jwt.getSubject());
        AccountResponse response = accountService.create(userId,request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);

    }


    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAccount (@AuthenticationPrincipal Jwt jwt){
        List<AccountResponse> responses = accountService.list(Long.valueOf(jwt.getSubject()));
        return new ResponseEntity<>(responses,HttpStatus.OK);
    }
}
