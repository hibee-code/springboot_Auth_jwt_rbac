package com.auth.jwt.service;

import com.auth.jwt.entity.User;
import com.auth.jwt.exception.ResourceNotFoundException;
import com.auth.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

/**
 * Central authorization checks for resource and ownership validation.
 */
@Service("securityService")
@RequiredArgsConstructor
public class SecurityService {

    private final UserRepository userRepository;

    public boolean canViewUser(Authentication authentication, Long userId) {
        return hasUserManagePermission(authentication) || isOwner(authentication, userId);
    }

    public boolean canManageUser(Authentication authentication, Long userId) {
        return hasUserManagePermission(authentication) && !isOwner(authentication, userId);
    }

    private boolean isOwner(Authentication authentication, Long userId) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return false;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            String email = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
            return user.getId().equals(userId);
        }
        return false;
    }

    private boolean hasUserManagePermission(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("USER_MANAGE")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
