package com.sourcream.qrcodescavengerhunt.config;

import com.sourcream.qrcodescavengerhunt.domain.entities.Role;
import com.sourcream.qrcodescavengerhunt.domain.entities.UserEntity;
import com.sourcream.qrcodescavengerhunt.services.AuthenticatedUserProvisioningService;
import com.sourcream.qrcodescavengerhunt.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class CustomJwtAuthenticationConverterTests {

    private final AuthenticatedUserProvisioningService authenticatedUserProvisioningService = mock(AuthenticatedUserProvisioningService.class);
    private final UserService userService = mock(UserService.class);
    private final CustomJwtAuthenticationConverter converter = new CustomJwtAuthenticationConverter(authenticatedUserProvisioningService, userService);

    @Test
    public void convertProvisionUserAndCreatesAuthenticatedToken() {
        Jwt jwt = createJwt();

        UserEntity user = new UserEntity();
        user.setEmail("test@example.com");
        user.setRole(Role.USER);

        when(userService.getUserByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        JwtAuthenticationToken authentication = (JwtAuthenticationToken) converter.convert(jwt);

        verify(authenticatedUserProvisioningService).provisionUserIfNeeded(jwt);

        verify(userService).getUserByEmail("test@example.com");

        assertThat(authentication.getToken()).isEqualTo(jwt);
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getAuthorities())
                .containsExactly(
                        new SimpleGrantedAuthority("ROLE_USER")
                );
        assertThat(authentication.getTokenAttributes())
                .containsAllEntriesOf(Map.of(
                   "sub", "google-subject",
                   "email", "test@example.com",
                   "name", "Test User"
                ));
    }

    @Test
    public void convertAssignsAdminAuthorityForAdminUser() {
        Jwt jwt = createJwt();

        UserEntity user = new UserEntity();
        user.setEmail("test@example.com");
        user.setRole(Role.ADMIN);

        when(userService.getUserByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        JwtAuthenticationToken authenticationToken = (JwtAuthenticationToken) converter.convert(jwt);

        assertThat(authenticationToken.getAuthorities())
                .containsExactly(
                        new SimpleGrantedAuthority("ROLE_ADMIN")
                );
    }

    private Jwt createJwt() {
        return Jwt.withTokenValue("token-value")
                .header("alg", "none")
                .subject("google-subject")
                .claim("email", "test@example.com")
                .claim("name", "Test User")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
    }
}
