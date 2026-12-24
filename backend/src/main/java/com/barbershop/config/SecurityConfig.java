
package com.barbershop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Public registration and login
                .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                // Create BARBER login account: ADMIN only
                .requestMatchers(HttpMethod.POST, "/api/users/barber")
                    .hasRole("ADMIN")

                // User management: ADMIN only
                .requestMatchers(HttpMethod.GET, "/api/users")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.DELETE, "/api/users/**")
                    .hasRole("ADMIN")

                // Public service viewing
                .requestMatchers(HttpMethod.GET, "/api/services/active")
                    .permitAll()

                .requestMatchers(HttpMethod.GET, "/api/services/*")
                    .permitAll()

                // Service management: ADMIN only
                .requestMatchers("/api/services/**")
                    .hasRole("ADMIN")

                // Public barber viewing
                .requestMatchers(HttpMethod.GET, "/api/barbers/active")
                    .permitAll()

                .requestMatchers(HttpMethod.GET, "/api/barbers/*")
                    .permitAll()

                // Barber management: ADMIN only
                .requestMatchers("/api/barbers/**")
                    .hasRole("ADMIN")

                // Public barber schedule viewing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/barber-schedules/barber/*/active"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/barber-schedules/barber/*"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/barber-schedules/*"
                ).permitAll()

                // Barber schedule management: ADMIN only
                .requestMatchers("/api/barber-schedules/**")
                    .hasRole("ADMIN")

                // Reports: ADMIN only
                .requestMatchers("/api/reports/**")
                    .hasRole("ADMIN")

                // Check barber availability: authenticated users
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/appointments/availability"
                ).hasAnyRole("CUSTOMER", "BARBER", "ADMIN")

                // Appointment creation: CUSTOMER only
                .requestMatchers(HttpMethod.POST, "/api/appointments")
                    .hasRole("CUSTOMER")

                // Customer views their own appointments
                .requestMatchers(HttpMethod.GET, "/api/appointments/my")
                    .hasRole("CUSTOMER")

                // Barber views their own appointments
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/appointments/barber/my"
                ).hasRole("BARBER")

                // Customer cancellation
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/appointments/*/cancel"
                ).hasRole("CUSTOMER")

                // Barber and admin can update appointment status
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/appointments/*/status"
                ).hasAnyRole("ADMIN", "BARBER")

                // All appointments: ADMIN only
                .requestMatchers(HttpMethod.GET, "/api/appointments")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/api/appointments/**")
                    .hasRole("ADMIN")

                // Other appointment updates: ADMIN only
                .requestMatchers(HttpMethod.PUT, "/api/appointments/**")
                    .hasRole("ADMIN")

                // All remaining requests require authentication
                .anyRequest().authenticated()
            )

            .httpBasic(basic -> {});

        return http.build();
    }
}
