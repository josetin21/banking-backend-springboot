package com.josetin.bankingproject.controller;


import com.josetin.bankingproject.dto.request.LoginRequest;
import com.josetin.bankingproject.entity.User;
import com.josetin.bankingproject.repo.UserRepository;
import com.josetin.bankingproject.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request){

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(()-> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new RuntimeException("Invalid password");
        }

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole()
        );

        return Map.of("token", token);
    }

}
