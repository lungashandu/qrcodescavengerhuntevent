package com.sourcream.qrcodescavengerhunt.services.impl;

import com.sourcream.qrcodescavengerhunt.domain.entities.UserEntity;
import com.sourcream.qrcodescavengerhunt.services.UserService;
import com.sourcream.qrcodescavengerhunt.util.UserUtil;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class CustomOidcUserService extends OidcUserService {

    UserService userService;
    UserUtil userUtil;

    public CustomOidcUserService(UserService userService, UserUtil userUtil) {
        this.userService = userService;
        this.userUtil = userUtil;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String email = oidcUser.getEmail();
        processOidcUser(oidcUser);

        UserEntity user = userService.getUserByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());

        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
    }

    public void processOidcUser(OidcUser oidcUser) {
        String email = oidcUser.getEmail();
        userService.getUserByEmail(email)
                .orElseGet(() -> {
                    UserEntity newUser = userUtil.formatUser(oidcUser);
                    return userService.saveUser(newUser);
                });
    }
}
