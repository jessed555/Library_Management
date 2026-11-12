package org.example.library_management.Config;

import org.example.library_management.Entity.User;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

import java.util.List;

public class WithMockCustomUserSecurityContextFactory
        implements WithSecurityContextFactory<WithMockCustomUser> {

    @Override
    public SecurityContext createSecurityContext(WithMockCustomUser annotation) {

        User user = new User();

        user.setId(annotation.id());
        user.setEmail(annotation.email());
        user.setName(annotation.name());
        user.setRole(Role.valueOf(annotation.role()));

        SecurityContext context = SecurityContextHolder.createEmptyContext();

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of(new SimpleGrantedAuthority(
                                "ROLE_" + annotation.role()
                        ))
                );

        context.setAuthentication(authentication);

        return context;
    }
}
