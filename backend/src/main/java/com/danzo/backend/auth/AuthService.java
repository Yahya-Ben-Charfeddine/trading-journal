package com.danzo.backend.auth;

import com.danzo.backend.shared.EmailAlreadyUsedException;
import com.danzo.backend.user.User;
import com.danzo.backend.user.UserRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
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


}
