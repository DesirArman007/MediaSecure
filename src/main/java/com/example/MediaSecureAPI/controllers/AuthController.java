package com.example.MediaSecureAPI.controllers;

import com.example.MediaSecureAPI.domain.AdminUserCreateRequest;
import com.example.MediaSecureAPI.domain.dtos.AdminUserCreateRequestDto;
import com.example.MediaSecureAPI.domain.dtos.AdminUserDto;
import com.example.MediaSecureAPI.domain.dtos.AuthResponse;
import com.example.MediaSecureAPI.domain.dtos.LoginRequest;
import com.example.MediaSecureAPI.domain.entity.AdminUser;
import com.example.MediaSecureAPI.mapper.AdminMapper;
import com.example.MediaSecureAPI.service.AdminUserService;
import com.example.MediaSecureAPI.service.AuthenticationService;
import com.example.MediaSecureAPI.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/auth")
public class AuthController {

    private final AdminMapper adminMapper;
    private final AdminUserService userService;
    private final JwtService jwtService;


    @PostMapping(path = "/signup")
    public ResponseEntity<AdminUserDto> signup(@RequestBody AdminUserCreateRequestDto createRequestDto){

        AdminUserCreateRequest createRequest = adminMapper.toAdminUserCreateRequest(createRequestDto);

        AdminUser user = userService.createUser(createRequest);

        AdminUserDto userDto = adminMapper.toAdminUserDto(user);

        return new ResponseEntity<>(userDto, HttpStatus.CREATED);
    }

    @PostMapping(path = "/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest loginRequest){
        String jwt = userService.authenticated(loginRequest);
        AuthResponse response = AuthResponse.builder()
                .token(jwt)
                .expiresIn(jwtService.getExpirationTime())
                .build();

        return ResponseEntity.ok(response);
    }


}
