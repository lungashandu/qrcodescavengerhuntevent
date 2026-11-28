package com.sourcream.qrcodescavengerhunt.config;

import com.sourcream.qrcodescavengerhunt.domain.entities.UserEntity;
import com.sourcream.qrcodescavengerhunt.services.AuthenticatedUserProvisioningService;
import com.sourcream.qrcodescavengerhunt.services.UserService;
import com.sourcream.qrcodescavengerhunt.util.UserUtil;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final UserService userService;
    private final AuthenticatedUserProvisioningService authenticatedUserProvisioningService;

    public CustomJwtAuthenticationConverter(AuthenticatedUserProvisioningService authenticatedUserProvisioningService, UserService userService) {
        this.userService = userService;
        this.authenticatedUserProvisioningService = authenticatedUserProvisioningService;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        authenticatedUserProvisioningService.provisionUserIfNeeded(jwt);
        String email = jwt.getClaimAsString("email");

        UserEntity user = userService.getUserByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Authenticated user not found: " + email)
                );

        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

        return new JwtAuthenticationToken(jwt, List.of(authority), email);
    }
}
