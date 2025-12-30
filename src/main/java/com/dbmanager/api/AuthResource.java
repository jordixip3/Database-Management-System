package com.dbmanager.api;

import com.dbmanager.model.User;
import com.dbmanager.service.AuthenticationService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private final AuthenticationService authService = new AuthenticationService();

    @POST
    @Path("/login")
    public Response login(LoginRequest request, @Context HttpServletRequest httpRequest) {
        try {
            User user = authService.authenticate(request.getUsername(), request.getPassword());

            if (user != null) {
                HttpSession session = httpRequest.getSession(true);
                session.setAttribute("userId", user.getId());
                session.setAttribute("username", user.getUsername());
                session.setAttribute("role", user.getRole().name());
                session.setMaxInactiveInterval(3600); // 1 hour

                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("user", user);
                response.put("sessionId", session.getId());

                return Response.ok(response).build();
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Invalid username or password");

                return Response.status(Response.Status.UNAUTHORIZED).entity(response).build();
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Authentication error: " + e.getMessage());

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }

    @POST
    @Path("/logout")
    public Response logout(@Context HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logged out successfully");

        return Response.ok(response).build();
    }

    @GET
    @Path("/session")
    public Response getSession(@Context HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);

        if (session != null && session.getAttribute("userId") != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("authenticated", true);
            response.put("userId", session.getAttribute("userId"));
            response.put("username", session.getAttribute("username"));
            response.put("role", session.getAttribute("role"));

            return Response.ok(response).build();
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("authenticated", false);

            return Response.status(Response.Status.UNAUTHORIZED).entity(response).build();
        }
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
