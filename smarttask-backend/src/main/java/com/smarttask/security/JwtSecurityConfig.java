package com.smarttask.security;

import io.quarkus.arc.DefaultBean;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.eclipse.microprofile.jwt.Claims;

import java.util.HashSet;
import java.util.Set;

@ApplicationScoped
public class JwtSecurityConfig {

    @Produces
    @DefaultBean
    public Set<String> getRoles() {
        Set<String> roles = new HashSet<>();
        roles.add("user");
        return roles;
    }
}

