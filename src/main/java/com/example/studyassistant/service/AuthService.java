package com.example.studyassistant.service;

import com.example.studyassistant.dto.LoginRequest;
import com.example.studyassistant.dto.RegisterRequest;
import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.UserRepository;
import com.example.studyassistant.security.PasswordUtil;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserSessionDto login(LoginRequest request) {
        String email = request.getEmail() == null ? "" : request.getEmail().trim();
        String password = request.getPassword() == null ? "" : request.getPassword().trim();

        String hashedPassword = PasswordUtil.hashPassword(password);

        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }

        User user = userOptional.get();

        if (!user.getPassword().equals(hashedPassword)) {
            throw new RuntimeException("Invalid email or password");
        }

        return new UserSessionDto(user.getId(), user.getEmail(), user.getRole());
    }

    public void register(RegisterRequest request) {
        String email = request.getEmail() == null ? "" : request.getEmail().trim();
        String password = request.getPassword() == null ? "" : request.getPassword().trim();
        String confirmPassword = request.getConfirmPassword() == null ? "" : request.getConfirmPassword().trim();

        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            throw new RuntimeException("Please fill in all fields");
        }

        if (!password.equals(confirmPassword)) {
            throw new RuntimeException("Passwords do not match");
        }

        if (password.length() < 4) {
            throw new RuntimeException("Password must be at least 4 characters");
        }

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("This email already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(PasswordUtil.hashPassword(password));
        user.setRole("user");

        userRepository.save(user);
    }

    public UserSessionDto guestLogin() {
        return new UserSessionDto(null, "guest", "guest");
    }
}