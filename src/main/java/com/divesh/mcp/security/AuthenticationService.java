package com.divesh.mcp.security;

import com.divesh.mcp.security.dto.LoginRequest;
import com.divesh.mcp.security.dto.RefreshRequest;
import com.divesh.mcp.security.dto.TokenResponse;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

/**
 * Orchestrates login and refresh. Login delegates credential checking to the
 * {@link AuthenticationManager} (BCrypt via the configured provider); refresh
 * verifies a refresh-typed JWT and mints a fresh token pair. Bad credentials
 * and bad/expired refresh tokens surface as {@link BadCredentialsException}
 * (mapped to HTTP 401 by the global handler).
 */
@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthenticationService(AuthenticationManager authenticationManager,
                                 UserDetailsService userDetailsService,
                                 JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserDetails user = userDetailsService.loadUserByUsername(request.username());
        return issue(user);
    }

    public TokenResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();
        try {
            if (!jwtService.isRefreshToken(token)) {
                throw new BadCredentialsException("Supplied token is not a refresh token");
            }
            UserDetails user = userDetailsService.loadUserByUsername(jwtService.extractUsername(token));
            if (!jwtService.isTokenValid(token, user)) {
                throw new BadCredentialsException("Refresh token is invalid or expired");
            }
            return issue(user);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Refresh token is invalid or expired", ex);
        }
    }

    private TokenResponse issue(UserDetails user) {
        return TokenResponse.bearer(
                jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user),
                jwtService.getAccessTokenExpirationSeconds());
    }
}
