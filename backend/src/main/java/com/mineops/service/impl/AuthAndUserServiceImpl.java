package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.RoleEntity;
import com.mineops.entity.UserEntity;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.IdentityRepositories.*;
import com.mineops.security.JwtTokenProvider;
import com.mineops.service.AuthAndUserService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthAndUserServiceImpl implements AuthAndUserService {
    private final AuthenticationManager authManager;
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    public AuthResponse login(LoginRequest request) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserEntity user = userRepo.findByEmail(request.email())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<String> roles = user.getRoles().stream().map(r -> r.getName().name()).sorted().toList();
        String token = jwtTokenProvider.generateToken(user.getEmail(), roles);
        auditHelper.record("LOGIN", "USER", user.getId().toString(), null, "Signed in with roles " + roles);
        return new AuthResponse(token, MineOpsMapper.toUserDto(user));
    }

    @Override
    public AuthUserDto createUser(CreateUserRequest req) {
        if (userRepo.existsByEmail(req.email())) {
            throw new ConflictException("User email already exists: " + req.email());
        }
        RoleEntity role = roleRepo.findByName(req.role())
            .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + req.role()));
        UserEntity saved = userRepo.save(UserEntity.builder()
            .fullName(req.fullName())
            .email(req.email())
            .passwordHash(passwordEncoder.encode(req.password()))
            .phone(req.phone())
            .assignedSiteId(req.assignedSiteId())
            .active(true)
            .roles(Set.of(role))
            .build());
        auditHelper.record("CREATE_USER", "USER", saved.getId().toString(), null, saved.getEmail() + " [" + req.role() + "]");
        return MineOpsMapper.toUserDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthUserDto> listUsers() {
        return userRepo.findAll().stream().map(MineOpsMapper::toUserDto).toList();
    }

    @Override
    public AuthUserDto updateUser(Long id, UpdateUserRequest req) {
        UserEntity user = userRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        String prev = "active=" + user.getActive() + ", site=" + user.getAssignedSiteId();
        user.setFullName(req.fullName());
        if (req.phone() != null) user.setPhone(req.phone());
        if (req.active() != null) user.setActive(req.active());
        user.setAssignedSiteId(req.assignedSiteId());
        if (req.role() != null) {
            RoleEntity role = roleRepo.findByName(req.role())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
            user.getRoles().clear();
            user.getRoles().add(role);
        }
        UserEntity saved = userRepo.save(user);
        auditHelper.record("UPDATE_USER", "USER", id.toString(), prev, "active=" + saved.getActive() + ", site=" + saved.getAssignedSiteId());
        return MineOpsMapper.toUserDto(saved);
    }

    @Override
    public String requestPasswordReset(String email) {
        UserEntity user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found for email: " + email));
        String token = "RST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        userRepo.save(user);
        auditHelper.record("PASSWORD_RESET_REQUEST", "USER", user.getId().toString(), null, "Reset token issued");
        return token;
    }

    @Override
    public void completePasswordReset(PasswordResetRequest req) {
        UserEntity user = userRepo.findByEmail(req.email())
            .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        if (req.token() == null || !req.token().equals(user.getResetToken()) || user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Invalid or expired password reset token");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepo.save(user);
        auditHelper.record("PASSWORD_RESET_COMPLETE", "USER", user.getId().toString(), null, "Password updated");
    }

    @Override
    @Transactional(readOnly = true)
    public AuthUserDto currentProfile() {
        UserEntity user = userRepo.findByEmail(validators.currentUsername())
            .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
        return MineOpsMapper.toUserDto(user);
    }
}
