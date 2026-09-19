package soa.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // ADMIN only
                .requestMatchers(
                    org.springframework.http.HttpMethod.POST,
                    "/categories"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.PUT,
                    "/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.DELETE,
                    "/categories/**"
                ).hasRole("ADMIN")

                // ADMIN + MANAGER + USER
                .requestMatchers(
                    org.springframework.http.HttpMethod.GET,
                    "/categories",
                    "/categories/**"
                ).hasAnyRole(
                    "ADMIN",
                    "MANAGER",
                    "USER"
                )

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}