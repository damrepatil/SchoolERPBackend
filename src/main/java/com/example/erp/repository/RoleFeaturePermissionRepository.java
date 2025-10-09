package com.example.erp.repository;

import com.example.erp.model.RoleFeaturePermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleFeaturePermissionRepository extends JpaRepository<RoleFeaturePermission, Long> {
    List<RoleFeaturePermission> findByRoleId(Long roleId);
    List<RoleFeaturePermission> findByRoleIdIn(List<Long> roleIds);
    RoleFeaturePermission findByRoleIdAndFeatureId(Long roleId, Long featureId);
}


