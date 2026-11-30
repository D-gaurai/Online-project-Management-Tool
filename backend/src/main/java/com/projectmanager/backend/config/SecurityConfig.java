package com.projectmanager.backend.config;

import com.projectmanager.backend.security.CustomUserDetailsService;
import com.projectmanager.backend.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * [Student Academic Note - Central Spring Security Architecture]:
 * This configuration class defines application-level security policies, authentication mechanisms,
 * and authorization filters.
 *
 * Core Engineering Concepts for Viva:
 * 1. Stateless Session Architecture: `SessionCreationPolicy.STATELESS` ensures the server creates no HTTP sessions.
 *    Each request must carry a valid Bearer JWT in the `Authorization` header, enabling horizontal scalability.
 * 2. CSRF (Cross-Site Request Forgery) Disabling: CSRF attacks rely on browsers automatically attaching session cookies.
 *    Because our REST API is stateless and uses custom `Authorization: Bearer <token>` headers, CSRF protection is unnecessary.
 * 3. Filter Chain Ordering: `JwtAuthFilter` executes BEFORE `UsernamePasswordAuthenticationFilter` to validate tokens
 *    and populate Spring's `SecurityContextHolder` before request dispatching.
 * 4. Password Security: BCryptPasswordEncoder incorporates salt hashing with computational cost factor against brute force.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(CustomUserDetailsService userDetailsService, JwtAuthFilter jwtAuthFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthFilter = jwtAuthFilter;
    }

    // [Student Note]: BCrypt hash algorithm with automatic random salt generation per password
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // [Student Note]: DaoAuthenticationProvider bridges Spring Security with our UserDetailsService and PasswordEncoder
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // [Student Note]: Exposes the AuthenticationManager bean for AuthServiceImpl to verify user credentials
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // [Student Note]: Security filter chain defining URL-level access control rules
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for stateless REST APIs using Bearer tokens
                .csrf(csrf -> csrf.disable())
                // Apply global Cross-Origin Resource Sharing (CORS) rules
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Enforce stateless session policy (no JSESSIONID)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Route authorization rules
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints: auth endpoints and static web assets
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/", "/*.html", "/*.json", "/*.png", "/*.ico", "/css/**", "/js/**").permitAll()
                        // Allow CORS preflight OPTIONS requests without authentication
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // All other API endpoints require authenticated JWT
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                // Insert JWT filter before standard username/password filter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // [Student Note - CORS Configuration]: Permits cross-origin requests from frontends running on different ports
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
