package com.example.erp.controller;

import com.example.erp.model.RoleFeaturePermission;
import com.example.erp.repository.RoleFeaturePermissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role-permissions")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:8080"})
public class RoleFeaturePermissionController {

    private final RoleFeaturePermissionRepository repository;

    public RoleFeaturePermissionController(RoleFeaturePermissionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<RoleFeaturePermission> listByRole(@RequestParam(required = false) Long roleId) {
        if (roleId == null) {
            return repository.findAll();
        }
        return repository.findByRoleId(roleId);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<RoleFeaturePermission> bulkUpsert(@RequestBody List<RoleFeaturePermission> items) {
        // Upsert: for each item, try find existing by (roleId, featureId); update if found, else create
        for (RoleFeaturePermission item : items) {
            if (item.getRoleId() == null || item.getFeatureId() == null) {
                continue;
            }
            RoleFeaturePermission existing = repository.findByRoleIdAndFeatureId(item.getRoleId(), item.getFeatureId());
            if (existing != null) {
                existing.setCanView(item.isCanView());
                existing.setCanCreate(item.isCanCreate());
                existing.setCanEdit(item.isCanEdit());
                existing.setCanDelete(item.isCanDelete());
                repository.save(existing);
            } else {
                repository.save(item);
            }
        }
        return repository.findAll();
    }
}


