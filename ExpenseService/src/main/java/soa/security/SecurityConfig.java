package soa.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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

                // =========================
                // ADMIN ONLY
                // =========================

                .requestMatchers(
                    HttpMethod.GET,
                    "/expenses"
                ).hasRole("ADMIN")


                // =========================
                // ADMIN + MANAGER + USER
                // =========================

                .requestMatchers(
                    HttpMethod.GET,
                    "/expenses/user/**"
                ).hasAnyRole(
                    "ADMIN",
                    "MANAGER",
                    "USER"
                )

                .requestMatchers(
                    HttpMethod.GET,
                    "/expenses/*"
                ).hasAnyRole(
                    "ADMIN",
                    "MANAGER",
                    "USER"
                )


                // =========================
                // ADMIN + USER
                // =========================

                .requestMatchers(
                    HttpMethod.POST,
                    "/expenses"
                ).hasAnyRole(
                    "ADMIN",
                    "USER"
                )

                .requestMatchers(
                    HttpMethod.PUT,
                    "/expenses/*"
                ).hasAnyRole(
                    "ADMIN",
                    "USER"
                )

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/expenses/*"
                ).hasAnyRole(
                    "ADMIN",
                    "USER"
                )


                // =========================
                // EVERYTHING ELSE
                // =========================

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}