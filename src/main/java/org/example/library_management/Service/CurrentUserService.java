package org.example.library_management.Service;


import lombok.extern.slf4j.Slf4j;
import org.example.library_management.Entity.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CurrentUserService {

    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            log.warn("Current user lookup failed: missing Authentication in SecurityContext");
            throw new AccessDeniedException("User is not authenticated");
        }

        if (!authentication.isAuthenticated()) {
            log.warn("Current user lookup failed: authentication.isAuthenticated=false (type={})",
                    authentication.getClass().getName());
            throw new AccessDeniedException("User is not authenticated");
        }

        if (!(authentication.getPrincipal() instanceof User user)) {
            Object principal = authentication.getPrincipal();
            log.warn("Current user lookup failed: principal is not User (principalType={})",
                    principal == null ? "null" : principal.getClass().getName());
            throw new AccessDeniedException("User is not authenticated");
        }

        log.debug("Current user resolved userId={}, email={}", user.getId(), user.getEmail());
        return user;
    }
}
