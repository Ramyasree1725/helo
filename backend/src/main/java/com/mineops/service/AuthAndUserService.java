package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import java.util.List;

public interface AuthAndUserService {
    AuthResponse login(LoginRequest request);
    AuthUserDto createUser(CreateUserRequest request);
    List<AuthUserDto> listUsers();
    AuthUserDto updateUser(Long id, UpdateUserRequest request);
    String requestPasswordReset(String email);
    void completePasswordReset(PasswordResetRequest request);
    AuthUserDto currentProfile();
}
