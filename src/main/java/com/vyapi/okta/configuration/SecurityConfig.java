package com.vyapi.okta.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, ClientRegistrationRepository repo) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/css/**", "/js/**").permitAll()
                // Role-based access (Prefix ROLE_ is added by our mapper below)
                // Change this temporarily to test
               // .requestMatchers("/admin-only").hasAuthority("ROLE_EVERYONE")
                .requestMatchers("/admin-only").hasAuthority("ROLE_ADMIN")
                .requestMatchers("/user-only").hasAuthority("ROLE_USER")
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth -> oauth
                .loginPage("/")
                .defaultSuccessUrl("/", true)
                .userInfoEndpoint(userInfo -> userInfo
                    .userAuthoritiesMapper(userAuthoritiesMapper())
                )
            )
            .logout(logout -> logout
                .logoutSuccessHandler(oidcLogoutSuccessHandler(repo))
            );
        return http.build();
    }


@Bean
public GrantedAuthoritiesMapper userAuthoritiesMapper() {
    return (authorities) -> {
        Set<GrantedAuthority> mappedAuthorities = new HashSet<>();

        logger.info("LOG STEP 1: Starting authority mapping. Incoming authorities: {}", authorities);

        authorities.forEach(authority -> {
            mappedAuthorities.add(authority);

            if (authority instanceof OidcUserAuthority) {
                OidcUserAuthority oidcAuth = (OidcUserAuthority) authority;
                Map<String, Object> attributes = oidcAuth.getAttributes();
                
                logger.info("LOG STEP 2: Attributes keys found from Okta: {}", attributes.keySet());

                if (attributes.containsKey("groups")) {
                    Object groups = attributes.get("groups");
                    logger.info("LOG STEP 3: Found 'groups' claim. Value type: {}. Value: {}", 
                                (groups != null ? groups.getClass().getName() : "null"), groups);

                    if (groups instanceof List) {
                        List<?> groupList = (List<?>) groups;
                        groupList.forEach(g -> {
                            String roleName = "ROLE_" + g.toString().toUpperCase();
                            logger.info("LOG STEP 4: Successfully mapping group '{}' to '{}'", g, roleName);
                            mappedAuthorities.add(new SimpleGrantedAuthority(roleName));
                        });
                    } else {
                        logger.warn("LOG STEP 3a: 'groups' claim was found but is NOT a List. It is a {}", 
                                    groups.getClass().getSimpleName());
                    }
                } else {
                    logger.error("LOG STEP 3b: CRITICAL - The 'groups' claim is MISSING from Okta attributes. Check Okta Claims/Scopes config.");
                }
            }
        });

        logger.info("LOG STEP 5: Mapping complete. Final authorities: {}", mappedAuthorities);
        return mappedAuthorities;
    };
}

    private LogoutSuccessHandler oidcLogoutSuccessHandler(ClientRegistrationRepository repo) {
        OidcClientInitiatedLogoutSuccessHandler handler = new OidcClientInitiatedLogoutSuccessHandler(repo);
        handler.setPostLogoutRedirectUri("http://localhost:8080/");
        return handler;
    }
}