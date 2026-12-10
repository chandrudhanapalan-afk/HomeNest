
package com.homenest.config;

import com.homenest.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public frontend pages
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/register.html",
                                "/login.html",
                                "/properties.html",
                                "/property-details.html",
                                "/tenant-dashboard.html",
                                "/owner-dashboard.html",
                                "/admin-dashboard.html",
                                "/add-property.html",
                                "/edit-property.html",
                                "/wishlist.html",
                                "/rental-requests.html",
                                "/house-visits.html",
                                "/chat.html",
                                "/notifications.html",
                                "/css/**",
                                "/js/**"
                        ).permitAll()

                        // Public authentication
                        .requestMatchers("/api/auth/**").permitAll()

                        .requestMatchers(
                                HttpMethod.POST, "/api/users"
                        ).permitAll()

                        // Admin APIs only
                        .requestMatchers(
                                HttpMethod.GET, "/api/users"
                        ).hasRole("ADMIN")

                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        // Owner APIs
                        .requestMatchers("/api/owner/**")
                        .hasRole("OWNER")

                        // Tenant APIs
                        .requestMatchers("/api/tenant/**")
                        .hasRole("TENANT")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
