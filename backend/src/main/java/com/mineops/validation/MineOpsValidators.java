package com.mineops.validation;

import com.mineops.entity.UserEntity;
import com.mineops.enums.RoleType;
import com.mineops.exception.MineOpsExceptions.ForbiddenOperationException;
import com.mineops.repository.IdentityRepositories.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class MineOpsValidators {
    private final UserRepo userRepo;

    public String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() ? auth.getName() : "system";
    }

    public void enforceSiteAccessIfScoped(Long targetSiteId) {
        if (targetSiteId == null) return;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return;
        boolean isSuperOrCentral = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN") || a.getAuthority().equals("ROLE_FINANCE_MANAGER"));
        if (isSuperOrCentral) return;

        userRepo.findByEmail(auth.getName()).ifPresent(u -> {
            if (u.getAssignedSiteId() != null && !Objects.equals(u.getAssignedSiteId(), targetSiteId)) {
                throw new ForbiddenOperationException("User is restricted to site ID " + u.getAssignedSiteId() + " and cannot access site ID " + targetSiteId);
            }
        });
    }

    public Long resolveEffectiveSiteFilter(Long requestedSiteId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return requestedSiteId;
        boolean isSuper = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN") || a.getAuthority().equals("ROLE_FINANCE_MANAGER"));
        if (isSuper) return requestedSiteId;
        UserEntity user = userRepo.findByEmail(auth.getName()).orElse(null);
        if (user != null && user.getAssignedSiteId() != null) {
            return user.getAssignedSiteId();
        }
        return requestedSiteId;
    }
}
