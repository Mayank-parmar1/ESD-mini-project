package com.academic.erp.config;

import com.academic.erp.security.ErpOidcUserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import com.academic.erp.security.JsonSecurityErrorWriter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ErpOidcUserService oidcUserService,
                                             JsonSecurityErrorWriter jsonSecurityErrorWriter,
                                             @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) throws Exception {
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setHeaderName("X-XSRF-TOKEN");
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        http
            .csrf(csrf -> csrf.csrfTokenRepository(csrfRepository)
    .csrfTokenRequestHandler(requestHandler))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/assets/**", "/favicon.ico", "/error", "/oauth2/**", "/login/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/**").authenticated()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll())
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(user -> user.oidcUserService(oidcUserService))
                .defaultSuccessUrl(frontendUrl + "/offers", true)
                .failureHandler((request, response, exception) -> {
                    String reason = "login_failed";
                    if (exception instanceof org.springframework.security.oauth2.core.OAuth2AuthenticationException oauthError) {
                        String code = oauthError.getError().getErrorCode();
                        if ("unauthorized_employee".equals(code)) reason = "unauthorized_employee";
                        else if ("unverified_email".equals(code)) reason = "unverified_email";
                    }
                    response.sendRedirect(frontendUrl + "/login?error=" + reason);
                }))
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(jsonSecurityErrorWriter, new AntPathRequestMatcher("/api/**"))
                .accessDeniedHandler(jsonSecurityErrorWriter))
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));
        return http.build();
    }
}
