package com.connectify.connectify.service;

import com.connectify.connectify.dto.AuthResponse;
import com.connectify.connectify.dto.LoginRequest;
import com.connectify.connectify.dto.RegisterRequest;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.entity.UserProfile;
import com.connectify.connectify.exception.BusinessRuleException;
import com.connectify.connectify.repository.UserRepository;
import com.connectify.connectify.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("Email is already registered");
        }

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));

        UserProfile profile = new UserProfile();
        profile.setHeadline(request.headline());
        profile.setUser(user);
        user.setProfile(profile);

        User savedUser = userRepository.save(user);
        return response(savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizedEmail, request.password()));
        User user = userRepository.findByEmail(normalizedEmail)
            .orElseThrow(() -> new BusinessRuleException("User account is unavailable"));
        return response(user);
    }

    private AuthResponse response(User user) {
        return new AuthResponse(user.getId(), user.getFullName(), user.getEmail(), jwtService.generateToken(user));
    }
}
