package com.dms.backend.service.impl;

import com.dms.backend.entity.Role;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.repository.RoleRepository;
import com.dms.backend.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link RoleService}.
 *
 * <p>Roles are a small, rarely-changing set (ADMIN, DEALER, EMPLOYEE).
 * No caching is applied — the dataset is tiny and JPA first-level cache
 * handles repeated lookups within a transaction.
 *
 * <p>No mutation methods — roles are managed via seed data only.
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Role> listAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Role findById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Role findByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role with name " + name + " not found"));
    }
}
