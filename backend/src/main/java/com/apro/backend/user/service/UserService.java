package com.apro.backend.user.service;

import com.apro.backend.user.dto.UserDto;
import com.apro.backend.user.entity.User;
import com.apro.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<UserDto> getAllUsers(UUID currentUserId) {

        List<User> users = userRepository.findByIdNot(currentUserId);

        return users.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .unreadMessageCount(0)
                .build();
    }
}