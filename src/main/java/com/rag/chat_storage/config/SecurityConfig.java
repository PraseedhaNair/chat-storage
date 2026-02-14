package com.rag.chat_storage.config;

import com.rag.chat_storage.security.ApiKeyFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
        prePostEnabled = true,   // Enable @PreAuthorize and @PostAuthorize annotations
        securedEnabled = true,  // Enable @Secured annotations
        jsr250Enabled = true    // Enable @RolesAllowed annotation
)
public class SecurityConfig {

    private final ApiKeyFilter apiKeyFilter;

    // Inject the ApiKeyFilter via constructor
    public SecurityConfig(ApiKeyFilter apiKeyFilter) {
        this.apiKeyFilter = apiKeyFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Disable CSRF for stateless API
        http.csrf(csrf -> csrf.disable())
                // Disable session creation and ensure stateless authentication
                .sessionManagement(session -> session.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS));

        http
                .authorizeHttpRequests(authz -> authz
                        // Secure these endpoints, requiring the "API_USER" role
                        .requestMatchers("/v1/sessions/**", "/v1/messages/**").hasRole("API_USER")

                        // Allow other requests without authentication
                        .anyRequest().permitAll()
                )
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())
                // Add API Key Filter before any authentication filter
                .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
