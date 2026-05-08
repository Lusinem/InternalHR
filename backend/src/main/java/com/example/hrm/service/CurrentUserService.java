package com.example.hrm.service;

import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.Role;
import com.example.hrm.exception.ResourceNotFoundException;
import com.example.hrm.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurrentUserService {
    private final AppUserRepository userRepository;

    public CurrentUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AppUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new ResourceNotFoundException("Current user not found");
        }
        return userRepository.findByUsernameIgnoreCase(authentication.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    @Transactional(readOnly = true)
    public Employee currentEmployee() {
        AppUser user = currentUser();
        if (user.getEmployee() == null) {
            throw new ResourceNotFoundException("No employee profile is linked to the current user");
        }
        return user.getEmployee();
    }

    public boolean hasAnyRole(AppUser user, Role... roles) {
        for (Role role : roles) {
            if (user.getRoles().contains(role)) {
                return true;
            }
        }
        return false;
    }
}
