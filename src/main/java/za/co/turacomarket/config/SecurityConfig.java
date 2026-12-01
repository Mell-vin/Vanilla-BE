package za.co.turacomarket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

/**
 * Buyers browse without signing in, so reading the catalogue is public. Everything
 * else needs an access token from Keycloak, sent as {@code Authorization: Bearer}.
 * What is under {@code /api/v1/admin} also needs the user to be an administrator.
 */
@Configuration
public class SecurityConfig {

    private static final String UNAUTHORIZED_BODY =
            """
            {"title":"Unauthorized","status":401,"detail":"Sign in to use this endpoint."}""";

    private static final String FORBIDDEN_BODY =
            """
            {"title":"Forbidden","status":403,"detail":"You are not allowed to do this."}""";

    private static final String[] PUBLIC_READS = {
        "/api/v1/settings",
        "/api/v1/search",
        "/api/v1/stores",
        "/api/v1/stores/*",
        "/api/v1/stores/*/categories",
        "/api/v1/stores/*/products",
        "/api/v1/stores/*/products/*",
        "/api/v1/stores/*/products/*/similar",
        "/api/v1/images/*",
        "/api/v1/logos/*",
    };

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http,
            AuthorizationManager<RequestAuthorizationContext> adminAccess) throws Exception {
        AuthenticationEntryPoint unauthorized = (request, response, exception) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.getWriter().write(UNAUTHORIZED_BODY);
        };
        AccessDeniedHandler forbidden = (request, response, exception) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.getWriter().write(FORBIDDEN_BODY);
        };

        return http
                // Stateless API with no cookies, so CSRF protection does not apply.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_READS).permitAll()
                        .requestMatchers("/api/v1/admin/**").access(adminAccess)
                        .anyRequest().authenticated())
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                .build();
    }
}
