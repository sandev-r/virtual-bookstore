package com.sandev.virtualbookstoreapp.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN;
import static jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    public static final String[] PUBLIC_URLS = {
            "/auth/login",
            "/auth/register",
            "/api/auth/login",
            "/api/auth/register",
            "/dashboard",
            "/auth/refresh",
            "/auth/resend-verification-email",
            "/auth/verify-email",
            "/auth/forgot-password",
            "/auth/reset-password",
            "/v2/api-docs",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/swagger-ui/**",
            "/webjars/**",
            "/swagger-ui.html",
            "/",
            "/index.html",
            "/admin/login",
            "/admin/dashboard",
            "/admin/books",
            "/api/admin/login",
            "/error",
            "/favicon.ico",
            "/css/**",
            "/js/**",
            "/images/**"
    };
    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http) throws Exception {
        return http.
                csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->  session.sessionCreationPolicy(STATELESS))
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                        .requestMatchers(PUBLIC_URLS)
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/books/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest()
                        .authenticated()
                )
                .addFilterBefore(this.jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            String uri = request.getRequestURI();

                            // REST APIs should NEVER redirect. Always return 401 JSON.
                            if (uri.startsWith("/api/")) {
                                response.sendError(SC_UNAUTHORIZED, "Unauthorized: Authentication required.");
                                return;
                            }

                            // If you have any non-API HTML pages left (e.g., Thymeleaf admin panel)
                            if (uri.startsWith("/admin/") && !uri.equals("/admin/login")) {
                                response.sendRedirect("/admin/login");
                            }
                            else {
                                response.sendError(SC_UNAUTHORIZED, "Unauthorized");
                            }
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            // Handles 403 Forbidden (e.g., a USER trying to access ADMIN API)
                            response.sendError(SC_FORBIDDEN, "Forbidden: You do not have permission to access this resource.");
                        })
                )
                .build();
    }
}
