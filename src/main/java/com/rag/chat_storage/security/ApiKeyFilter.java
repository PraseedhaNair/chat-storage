package com.rag.chat_storage.security;

import com.rag.chat_storage.config.ApiKeyConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;


@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-KEY";

    private final ApiKeyConfig apiKeyConfig;

    public ApiKeyFilter(ApiKeyConfig apiKeyConfig) {
        this.apiKeyConfig = apiKeyConfig;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String apiKey = request.getHeader(API_KEY_HEADER);
        String validApiKey = apiKeyConfig.getApiKey();  // Use API key from the config

        System.out.println("Valid API Key from properties: " + validApiKey);
        System.out.println("Received API Key from request: " + apiKey);

        // Exclude Swagger paths from API Key validation
        if (request.getRequestURI().startsWith("/swagger-ui") || request.getRequestURI().startsWith("/v3/api-docs")) {
            filterChain.doFilter(request, response);  // Skip API key check for Swagger-related paths
            return;
        }

        // Map the API key to a userId (this part depends on your implementation)
        String userId = getUserIdFromApiKey(apiKey); // Custom logic to extract userId from API Key

        // If userId is found, set the authentication in SecurityContext
        if (userId != null) {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(userId, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_API_USER")));

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: API Key doesn't map to a user");
            return;
        }

        // If API Key is valid, authenticate the request
   /*     var authentication = new UsernamePasswordAuthenticationToken("apiUser", null, null);
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));*/

        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken("apiuser", null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_API_USER"))); // Custom authority without ROLE_ prefix


        // Set the authentication in the SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        filterChain.doFilter(request, response);  // Proceed if valid
    }

    private String getUserIdFromApiKey(String apiKey) {
        // Here you would query your database or other data source to map the API key to a userId
        // For now, we return a static userId for simplicity
        return "user123";  // This should be replaced with actual logic to fetch userId from API key
    }
}
