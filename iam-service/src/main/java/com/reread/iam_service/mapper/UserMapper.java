package com.reread.iam_service.mapper;

import java.time.OffsetDateTime;

import org.springframework.stereotype.Component;

import com.reread.iam_service.dtos.RegisterRequest;
import com.reread.iam_service.dtos.UserResponse;
import com.reread.iam_service.entity.User;

@Component
public class UserMapper {

    // Convert registration request into User entity
    public User toEntity(RegisterRequest request) {

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        // Password hashing will happen in the service layer
        user.setPassword(request.getPassword());

        user.setRole("BUYER");
        user.setStatus("ACTIVE");
        user.setCreatedAt(OffsetDateTime.now());

        return user;
    }

    // Convert User entity into safe response DTO
    public UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}