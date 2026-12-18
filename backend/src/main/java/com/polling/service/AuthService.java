package com.polling.service;

import com.polling.dto.request.LoginRequest;
import com.polling.dto.request.RegisterRequest;
import com.polling.dto.response.AuthResponse;
import com.polling.dto.response.UserResponse;
import com.polling.exception.ConflictException;
import com.polling.model.Role;
import com.polling.model.User;
import com.polling.repository.UserRepository;
import com.polling.security.CustomUserDetails;
import com.polling.security.JwtService;
import com.polling.util.ValidationUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Handles user registration, credential authentication, JWT issuance, and profile retrieval.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        String username = ValidationUtils.normalizeText(request.getUsername());
        String email = ValidationUtils.normalizeEmail(request.getEmail());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("This username is already taken");
        }

        // Security invariant: public registration always assigns Role.USER regardless of client input.
        User newUser = new User(
                username,
                email,
                passwordEncoder.encode(request.getPassword()),
                Role.USER,
                Instant.now()
        );

        User savedUser;
        try {
            savedUser = userRepository.save(newUser);
        } catch (DuplicateKeyException ex) {
            throw new ConflictException("Username or email is already registered");
        }

        String token = jwtService.generateToken(savedUser);
        return new AuthResponse(token, jwtService.getExpirationMs(), toUserResponse(savedUser));
    }

    public AuthResponse login(LoginRequest request) {
        String identifier = ValidationUtils.normalizeText(request.getIdentifier());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, request.getPassword())
        );

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = principal.getUser();
        String token = jwtService.generateToken(user);

        return new AuthResponse(token, jwtService.getExpirationMs(), toUserResponse(user));
    }

    public UserResponse getCurrentUser(CustomUserDetails principal) {
        if (principal == null) {
            throw new InsufficientAuthenticationException("Authentication is required");
        }
        return toUserResponse(principal.getUser());
    }

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
