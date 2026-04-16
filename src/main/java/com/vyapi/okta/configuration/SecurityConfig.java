package com.vyapi.okta.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

@Configuration
@EnableWebSecurity
   public class SecurityConfig {

//     private final ClientRegistrationRepository clientRegistrationRepository;

//     public SecurityConfig(ClientRegistrationRepository clientRegistrationRepository) {
//         this.clientRegistrationRepository = clientRegistrationRepository;
//     }

//     @Bean
//     public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//         http
//             .authorizeHttpRequests(auth -> auth
//                 .requestMatchers("/error**").permitAll()
//                 .anyRequest().authenticated() // Forces login for the root "/"
//             )
//             .oauth2Login(oauth2 -> oauth2
//                 .defaultSuccessUrl("/", true) // Goes to dashboard after Okta login
//             )
//             .logout(logout -> logout
//                 // Match GET /logout for the button link
//                 .logoutRequestMatcher(request -> 
//                     "GET".equals(request.getMethod()) && "/logout".equals(request.getServletPath())
//                 )
//                 .logoutSuccessHandler(oidcLogoutSuccessHandler())
//                 .invalidateHttpSession(true)
//                 .clearAuthentication(true)
//                 .deleteCookies("JSESSIONID")
//             );

//         return http.build();
//     }

//     private LogoutSuccessHandler oidcLogoutSuccessHandler() {
//         OidcClientInitiatedLogoutSuccessHandler handler = 
//             new OidcClientInitiatedLogoutSuccessHandler(this.clientRegistrationRepository);
        
//         // This URI MUST be in your Okta "Sign-out redirect URIs" list
//         handler.setPostLogoutRedirectUri("{baseUrl}/"); 
//         return handler;
//     }
// }



    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, ClientRegistrationRepository repo) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/css/**", "/js/**").permitAll() // Home is public
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth -> oauth
                .loginPage("/")               // This is your landing page
                .failureUrl("/?error=true")   // If login fails, redirect back home with an error flag
                .defaultSuccessUrl("/", true) // If login works, go home and show name/logout button
            )
            .oauth2Login(oauth -> oauth
                .defaultSuccessUrl("/", true) // Go back home after login
            )
            .logout(logout -> logout
                .logoutSuccessHandler(oidcLogoutSuccessHandler(repo))
            );
        return http.build();
    }

    private LogoutSuccessHandler oidcLogoutSuccessHandler(ClientRegistrationRepository repo) {
        OidcClientInitiatedLogoutSuccessHandler handler = new OidcClientInitiatedLogoutSuccessHandler(repo);
        // Hardcode this for testing to ensure no variable resolution errors
        handler.setPostLogoutRedirectUri("http://localhost:8080/");
        return handler;
    }
}