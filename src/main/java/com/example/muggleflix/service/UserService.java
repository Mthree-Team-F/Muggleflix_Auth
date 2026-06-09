package com.example.muggleflix.service;

import com.example.muggleflix.dto.auth.LoginRequest;
import com.example.muggleflix.dto.auth.RegisterRequest;
import com.example.muggleflix.dto.user.UserResponse;
import com.example.muggleflix.dto.user.UserUpdateRequest;
import com.example.muggleflix.entity.User;
import java.util.List;

public interface UserService {

    UserResponse register(RegisterRequest request);

    User login(LoginRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);
}
