package com.danzo.backend.auth;

import com.danzo.backend.shared.EmailAlreadyUsedException;
import com.danzo.backend.shared.InvalidCredentialException;
import com.danzo.backend.user.User;
import com.danzo.backend.user.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }
    public UserResponse register(RegisterRequest request){
        String email = request.email().toLowerCase().trim();
        if(userRepo.existsByEmail(email)){
            throw new EmailAlreadyUsedException();
        }
        String passwordHashed = passwordEncoder.encode(request.password());
        User user = new User(email,passwordHashed);
        User saved = userRepo.save(user);
        return new UserResponse(saved.getId(), saved.getEmail());
    }


    public LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase().trim();
        User user = userRepo.findByEmail(email)
                .orElseThrow(()-> new InvalidCredentialException());
        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new InvalidCredentialException();
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("trading-journal")
                .issuedAt(now)
                .expiresAt(now.plus(1, ChronoUnit.HOURS))
                .subject(user.getId().toString())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token= jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
        return new LoginResponse(token);
    }
}
