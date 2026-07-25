package com.divesh.mcp.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * In-memory {@link UserDetailsService} seeding one demo account per role
 * (ADMIN, SELLER, FINANCE, OPERATIONS, ANALYST). Passwords are BCrypt-hashed at
 * startup. This is a self-contained stand-in for a real user store; swapping in
 * a JPA-backed implementation only requires replacing this class, since the
 * rest of the security stack depends solely on the {@code UserDetailsService}
 * contract.
 *
 * <p><strong>Why a fresh {@link UserDetails} per call:</strong> Spring's
 * {@code ProviderManager} erases credentials on the returned principal after a
 * successful authentication ({@code eraseCredentialsAfterAuthentication}). If we
 * handed out a cached, shared {@code User} instance, that first login would null
 * out its stored password and every later login for the same user would fail
 * with "Bad credentials". Building a new instance on each lookup keeps the
 * seeded credentials intact.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private record Account(String username, String encodedPassword, String role) {
    }

    private final Map<String, Account> accounts;

    public AppUserDetailsService(PasswordEncoder passwordEncoder) {
        this.accounts = Map.of(
                "admin", new Account("admin", passwordEncoder.encode("Admin@123"), "ADMIN"),
                "seller", new Account("seller", passwordEncoder.encode("Seller@123"), "SELLER"),
                "finance", new Account("finance", passwordEncoder.encode("Finance@123"), "FINANCE"),
                "ops", new Account("ops", passwordEncoder.encode("Ops@123"), "OPERATIONS"),
                "analyst", new Account("analyst", passwordEncoder.encode("Analyst@123"), "ANALYST")
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accounts.get(username);
        if (account == null) {
            throw new UsernameNotFoundException("Unknown user: " + username);
        }
        // A fresh instance every call — see the class Javadoc.
        return User.withUsername(account.username())
                .password(account.encodedPassword())
                .roles(account.role())
                .build();
    }
}
