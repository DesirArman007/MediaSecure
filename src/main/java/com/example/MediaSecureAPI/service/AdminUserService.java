package com.example.MediaSecureAPI.service;

import com.example.MediaSecureAPI.domain.AdminUserCreateRequest;
import com.example.MediaSecureAPI.domain.dtos.LoginRequest;
import com.example.MediaSecureAPI.domain.entity.AdminUser;
import com.example.MediaSecureAPI.exception.UserAlreadyExistByEmailException;
import com.example.MediaSecureAPI.repository.AdminUserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    public AdminUser createUser(AdminUserCreateRequest createRequest){
        if(adminUserRepository.existsByEmail(createRequest.getEmail())){
            throw new UserAlreadyExistByEmailException("User alreasy with email: "+createRequest.getEmail());
        }

        AdminUser user = AdminUser.builder()
                .email(createRequest.getEmail())
                .hashedPassword(passwordEncoder.encode(createRequest.getPassword()))
                .createdAt(LocalDateTime.now())
                .build();

        adminUserRepository.save(user);

        return user;

    }

    public String authenticated(LoginRequest loginRequest) {
        // This line will validate username/password using your UserDetailsService
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        // If authentication succeeds, load the UserDetails for JWT generation
        UserDetails userDetails = adminUserRepository.findByEmail(loginRequest.getEmail())
                .map(user -> User.builder()
                        .username(user.getEmail())
                        .password(user.getHashedPassword()) // hashed password from DB
                        .build())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return jwtService.generateToken(userDetails);
    }


}
