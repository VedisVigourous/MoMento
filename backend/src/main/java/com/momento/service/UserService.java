package com.momento.service;

import com.momento.dto.CreateUserRequest;
import com.momento.dto.UserResponse;
import com.momento.entity.User;
import com.momento.exception.BadRequestException;
import com.momento.exception.ConflictException;
import com.momento.exception.ResourceNotFoundException;
import com.momento.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ConflictException("A user with email '" + normalizedEmail + "' already exists");
        }
        User user = User.builder()
                .email(normalizedEmail)
                .name(request.name().trim())
                .avatarUrl(request.avatarUrl())
                .build();
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public User resolveOrCreateUser(UUID userId, String email, String name) {
        if (userId != null) {
            return userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        }
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Either userId or email must be provided");
        }
        String normalizedEmail = email.trim().toLowerCase();
        return userRepository.findByEmail(normalizedEmail)
                .orElseGet(() -> {
                    String resolvedName = (name != null && !name.isBlank())
                            ? name.trim()
                            : normalizedEmail.substring(0, normalizedEmail.indexOf('@'));
                    return userRepository.save(User.builder()
                            .email(normalizedEmail)
                            .name(resolvedName)
                            .build());
                });
    }
}
