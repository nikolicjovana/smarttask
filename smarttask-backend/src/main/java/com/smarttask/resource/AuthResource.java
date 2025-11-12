package com.smarttask.resource;

import com.smarttask.dto.AuthResponse;
import com.smarttask.dto.LoginRequest;
import com.smarttask.dto.RegisterRequest;
import com.smarttask.entity.User;
import com.smarttask.service.AuthService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final Logger LOG = Logger.getLogger(AuthResource.class);

    @Inject
    AuthService authService;

    @POST
    @Path("/register")
    public Response register(RegisterRequest request) {
        try {
            if (request.username == null || request.username.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Username is required\"}").build();
            }
            if (request.email == null || request.email.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Email is required\"}").build();
            }
            if (request.password == null || request.password.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Password is required\"}").build();
            }

            User user = authService.registerUser(
                    request.username,
                    request.email,
                    request.password,
                    request.firstName,
                    request.lastName
            );

            String token = authService.generateToken(user.username, user.id.toString());
            AuthResponse response = new AuthResponse(token, user.username, user.id.toString());

            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (RuntimeException e) {
            LOG.error("Registration error", e);
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        } catch (Exception e) {
            LOG.error("Unexpected error during registration", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Registration failed\"}").build();
        }
    }

    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        try {
            if (request.username == null || request.username.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Username is required\"}").build();
            }
            if (request.password == null || request.password.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Password is required\"}").build();
            }

            User user = authService.authenticateUser(request.username, request.password);
            String token = authService.generateToken(user.username, user.id.toString());
            AuthResponse response = new AuthResponse(token, user.username, user.id.toString());

            return Response.ok(response).build();
        } catch (RuntimeException e) {
            LOG.error("Login error", e);
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Invalid credentials\"}").build();
        } catch (Exception e) {
            LOG.error("Unexpected error during login", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Login failed\"}").build();
        }
    }
}

