package com.mineops.repository;

import com.mineops.entity.*;
import com.mineops.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public class IdentityRepositories {
    public interface RoleRepo extends JpaRepository<RoleEntity, Long> {
        Optional<RoleEntity> findByName(RoleType name);
    }

    public interface UserRepo extends JpaRepository<UserEntity, Long> {
        Optional<UserEntity> findByEmail(String email);
        boolean existsByEmail(String email);
    }

    public interface MiningSiteRepo extends JpaRepository<MiningSiteEntity, Long> {
        boolean existsBySiteCode(String siteCode);
    }

    public interface DepartmentRepo extends JpaRepository<DepartmentEntity, Long> {
        boolean existsByCode(String code);
        List<DepartmentEntity> findBySiteId(Long siteId);
    }
}
