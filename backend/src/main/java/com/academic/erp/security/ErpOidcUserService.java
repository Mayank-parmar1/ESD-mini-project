package com.academic.erp.security;

import com.academic.erp.exception.ResourceNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.Set;

@Service
public class ErpOidcUserService extends OidcUserService {
    private final RoleService roles;
    public ErpOidcUserService(RoleService roles) { this.roles = roles; }
    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(request);
        try {
            if (!Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
                throw new OAuth2AuthenticationException(new OAuth2Error(
                    "unverified_email", "Google must verify the employee e-mail address before portal access.", null));
            }
            String role = roles.roleFor(oidcUser.getEmail());
            Set<org.springframework.security.core.GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());
            authorities.add(new SimpleGrantedAuthority(role));
            return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo(), "email");
        } catch (ResourceNotFoundException ex) {
            throw new OAuth2AuthenticationException(new OAuth2Error("unauthorized_employee", ex.getMessage(), null));
        }
    }
}
