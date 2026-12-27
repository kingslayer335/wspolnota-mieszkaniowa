package org.example.commonwealth.config;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AuthConfig authConfig;

    @Value("${app.cors-origin}")
    private String corsOrigin;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    // zakończenie strumienia SSE to osobny dispatch, już bez tokena
                    .dispatcherTypeMatchers(DispatcherType.ASYNC).permitAll()
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth").permitAll()
                    .requestMatchers("/users/me").hasRole("USER")
                    .requestMatchers(HttpMethod.GET, "/users/{userId}").hasRole("USER")
                    .requestMatchers("/users/me/password").hasRole("USER")
                    .requestMatchers("/users").hasRole("ADMIN")
                    .requestMatchers("/users/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/users/{userId}").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/apartments").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/apartments/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PATCH, "/apartments/**").hasRole("ADMIN")
                    .requestMatchers("/apartments").hasRole("USER")
                    .requestMatchers(HttpMethod.GET,"/issues").hasRole("USER")
                    .requestMatchers(HttpMethod.POST,"/issues").hasRole("USER")
                    .requestMatchers(HttpMethod.DELETE,"/issues/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/attachments/**").hasRole("ADMIN")
                    .requestMatchers("/attachments/**").hasRole("USER")
                    .requestMatchers(HttpMethod.GET, "/documents/{documentId}").hasRole("USER")
                    .requestMatchers(HttpMethod.GET, "/documents").hasRole("USER")
                    .requestMatchers("/documents/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/payments/**").hasRole("USER")
                    .requestMatchers(HttpMethod.PATCH, "/payments/{paymentId}/status").hasRole("USER")
                    .requestMatchers("/payments/**").hasRole("ADMIN")
                    .anyRequest().authenticated()
            ).exceptionHandling(exception -> exception
                    .authenticationEntryPoint((request, response, authException) -> {
                        response.setStatus(401);
                        response.setContentType("application/json");
                        response.getWriter().write("{\"error\": \"Nieautoryzowany dostęp - zaloguj się.\"}");
                    })
                    .accessDeniedHandler((request, response, accessDeniedException) -> {
                        response.setStatus(403);
                        response.setContentType("application/json");
                        response.getWriter().write("{\"error\": \"Brak uprawnień do tego zasobu.\"}");
                    })
            )
            .httpBasic(Customizer.withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
            .authenticationProvider(authConfig.authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(corsOrigin)); // Twój Angular
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}