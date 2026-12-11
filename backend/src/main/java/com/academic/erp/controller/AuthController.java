package com.academic.erp.controller;

import com.academic.erp.dto.CurrentUserResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    @GetMapping("/me")
    public CurrentUserResponse me(Authentication authentication, CsrfToken csrfToken) {
        OidcUser user = (OidcUser) authentication.getPrincipal();
        String role = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
            .filter(a -> a.equals("ROLE_ADMIN") || a.equals("ROLE_USER")).findFirst().orElse("ROLE_USER");
        csrfToken.getToken(); // forces token creation so the XSRF-TOKEN cookie is available to the browser
        return new CurrentUserResponse(user.getFullName(), user.getEmail(), user.getPicture(), role);
    }
}
