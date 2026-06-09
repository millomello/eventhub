package com.academy.eventhub.service;

import com.academy.eventhub.dto.UserRequest;
import com.academy.eventhub.dto.UserResponse;
import com.academy.eventhub.dto.UserRoleRequest;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.mapper.UserMapper;
import com.academy.eventhub.model.Profile;
import com.academy.eventhub.model.Role;
import com.academy.eventhub.model.RoleName;
import com.academy.eventhub.model.User;
import com.academy.eventhub.repository.RoleRepository;
import com.academy.eventhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userMapper.toResponseList(userRepository.findAllByOrderByIdAsc());
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserById(id));
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        return userMapper.toResponse(findUserByEmail(email));
    }

    @Transactional
    public UserResponse createUser(UserRequest request) {
        String email = request.getEmail().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ValidationException("Password is required");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(findRoleByName(request.getRole()));
        user.setBanned(request.isBanned());
        setProfileData(user, request);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = findUserById(id);
        String email = request.getEmail().toLowerCase();

        userRepository.findByEmail(email)
                .filter(existingUser -> !existingUser.getId().equals(id))
                .ifPresent(existingUser -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
                });

        user.setEmail(email);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setRole(findRoleByName(request.getRole()));
        user.setBanned(request.isBanned());
        setProfileData(user, request);

        return userMapper.toResponse(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        userRepository.delete(user);
    }

    @Transactional
    public UserResponse updateUserRole(Long id, UserRoleRequest request) {
        User user = findUserById(id);
        user.setRole(findRoleByName(request.getRole()));

        if (request.getRole() == RoleName.ADMIN) {
            user.setBanned(false);
        }

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse banUser(Long id) {
        User user = findUserById(id);

        if (user.getRole().getName() == RoleName.ADMIN) {
            throw new ValidationException("Admin users cannot be banned");
        }

        user.setBanned(true);
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse unbanUser(Long id) {
        User user = findUserById(id);
        user.setBanned(false);
        return userMapper.toResponse(user);
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Role findRoleByName(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }

    private void setProfileData(User user, UserRequest request) {
        Profile profile = user.getProfile();

        if (profile == null) {
            profile = new Profile();
            profile.setUser(user);
            user.setProfile(profile);
        }

        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
    }
}
