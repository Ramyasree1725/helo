package com.mineops.controller;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.SiteStatus;
import com.mineops.service.AuthAndUserService;
import com.mineops.service.SiteAndMineralService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class IdentityAndSiteController {
    private final AuthAndUserService authUserService;
    private final SiteAndMineralService siteMineralService;

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("success", true, "status", "UP", "service", "MINEOPS Enterprise Mining ERP API");
    }

    // Auth
    @PostMapping("/auth/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Login successful", authUserService.login(req));
    }

    @GetMapping("/auth/me")
    public ApiResponse<AuthUserDto> me() {
        return ApiResponse.ok(authUserService.currentProfile());
    }

    @PostMapping("/auth/password-reset-request")
    public ApiResponse<String> requestReset(@RequestParam String email) {
        return ApiResponse.ok("Reset token generated", authUserService.requestPasswordReset(email));
    }

    @PostMapping("/auth/password-reset")
    public ApiResponse<Void> completeReset(@Valid @RequestBody PasswordResetRequest req) {
        authUserService.completePasswordReset(req);
        return ApiResponse.ok("Password updated successfully", null);
    }

    // Users (SUPER_ADMIN)
    @GetMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<List<AuthUserDto>> listUsers() {
        return ApiResponse.ok(authUserService.listUsers());
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<AuthUserDto>> createUser(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("User created", authUserService.createUser(req)));
    }

    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<AuthUserDto> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
        return ApiResponse.ok("User updated", authUserService.updateUser(id, req));
    }

    // Mining Sites & Departments
    @GetMapping("/sites")
    public ApiResponse<List<MiningSiteDto>> listSites() {
        return ApiResponse.ok(siteMineralService.listSites());
    }

    @PostMapping("/sites")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER')")
    public ResponseEntity<ApiResponse<MiningSiteDto>> createSite(@Valid @RequestBody MiningSiteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Mining site created", siteMineralService.createSite(req)));
    }

    @PutMapping("/sites/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER')")
    public ApiResponse<MiningSiteDto> updateSite(@PathVariable Long id, @Valid @RequestBody MiningSiteRequest req) {
        return ApiResponse.ok("Mining site updated", siteMineralService.updateSite(id, req));
    }

    @PatchMapping("/sites/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER')")
    public ApiResponse<MiningSiteDto> toggleSiteStatus(@PathVariable Long id, @RequestParam SiteStatus status) {
        return ApiResponse.ok("Site status updated", siteMineralService.toggleSiteStatus(id, status));
    }

    @GetMapping("/sites/departments")
    public ApiResponse<List<DepartmentDto>> listDepartments(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(siteMineralService.listDepartments(siteId));
    }

    @PostMapping("/sites/departments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','HR_MANAGER')")
    public ResponseEntity<ApiResponse<DepartmentDto>> createDepartment(@Valid @RequestBody DepartmentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Department created", siteMineralService.createDepartment(req)));
    }

    // Minerals & Resource Records
    @GetMapping("/minerals")
    public ApiResponse<List<MineralDto>> listMinerals() {
        return ApiResponse.ok(siteMineralService.listMinerals());
    }

    @PostMapping("/minerals")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','PRODUCTION_MANAGER')")
    public ResponseEntity<ApiResponse<MineralDto>> createMineral(@Valid @RequestBody MineralRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Mineral registered", siteMineralService.createMineral(req)));
    }

    @GetMapping("/minerals/resources")
    public ApiResponse<List<ResourceRecordDto>> listResourceRecords(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(siteMineralService.listResourceRecords(siteId));
    }

    @PostMapping("/minerals/resources")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','PRODUCTION_MANAGER')")
    public ResponseEntity<ApiResponse<ResourceRecordDto>> createResourceRecord(@Valid @RequestBody ResourceRecordRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Resource record created", siteMineralService.createResourceRecord(req)));
    }
}
