package com.clinic.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Set;

public class CustomSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

        if (roles.contains("ROLE_ADMIN")) {
            response.sendRedirect("/");
        } else if (roles.contains("ROLE_RECEPTION")) {
            response.sendRedirect("/patients");
        } else if (roles.contains("ROLE_CASHIER")) {
            response.sendRedirect("/cashier");
        } else if (roles.contains("ROLE_DOCTOR")) {
            response.sendRedirect("/visits");
        } else if (roles.contains("ROLE_LAB_TECH")) {
            response.sendRedirect("/lab");
        } else if (roles.contains("ROLE_PHARMACIST")) {
            response.sendRedirect("/pharmacy");
        } else {
            response.sendRedirect("/");
        }
    }
}
