package com.divesh.mcp.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Stateless JWT security.
 *
 * <p>Deliberately left open (so existing behaviour keeps working):
 * <ul>
 *   <li>{@code /auth/**} — login/refresh must be reachable without a token.</li>
 *   <li>{@code /mcp/**} — the MCP server endpoint used by connectors.</li>
 *   <li>{@code /actuator/health/**}, {@code /actuator/info},
 *       {@code /actuator/prometheus} — liveness/readiness probes (Docker
 *       healthcheck) and metric scraping.</li>
 * </ul>
 *
 * <p>Everything under {@code /api/v1/**} is authenticated and further gated by
 * role. Authentication failures return 401 (via the entry point) and
 * authorization failures return 403 (via the access-denied handler), both wired
 * by Spring Security's exception-translation filter.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Let the container's ERROR/FORWARD re-dispatches through, so an
                        // access-denied 403 isn't re-authorized as an anonymous 401 when
                        // it forwards to /error.
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                        .requestMatchers(
                                "/auth/**",
                                "/mcp/**",
                                "/actuator/health/**",
                                "/actuator/info",
                                "/actuator/prometheus",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/v1/analytics/**", "/api/v1/reports/**")
                        .hasAnyRole("ANALYST", "ADMIN")
                        .requestMatchers("/api/v1/payouts/**", "/api/v1/commission-rules/**", "/api/v1/commission/**")
                        .hasAnyRole("FINANCE", "ADMIN")
                        .requestMatchers("/api/v1/shipments/**", "/api/v1/inventory/**")
                        .hasAnyRole("OPERATIONS", "ADMIN")
                        .requestMatchers("/api/v1/sellers/**", "/api/v1/products/**",
                                "/api/v1/orders/**", "/api/v1/rewards/**")
                        .hasAnyRole("SELLER", "ADMIN")
                        .anyRequest().authenticated())
                // 401 when a request has no / invalid authentication; 403 when an
                // authenticated principal lacks the required role.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request, response, denied) ->
                                response.sendError(HttpStatus.FORBIDDEN.value())))
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
