package com.divami.familyleague.config;

import com.divami.familyleague.security.JwtAuthFilter;
import com.divami.familyleague.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsServiceImpl userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Auth
                .requestMatchers("/api/auth/**").permitAll()
                // API docs
                .requestMatchers("/swagger-ui/**", "/api-docs/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                // Public read-only lookups (no auth needed)
                .requestMatchers(org.springframework.http.HttpMethod.GET,
                        "/api/sports/**",
                        "/api/leagues/**",
                        "/api/teams/**",
                        "/api/venues/**",
                        "/api/seasons/**",
                        "/api/matches/**").permitAll()
                // Admin-only write endpoints
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // Public read-only lookups (no auth)
                .requestMatchers(org.springframework.http.HttpMethod.GET,
                        "/api/players/**").permitAll()
                // Leaderboard — public read
                .requestMatchers(org.springframework.http.HttpMethod.GET,
                        "/api/seasons/*/leaderboard/**").permitAll()
                // Match result — public read
                .requestMatchers(org.springframework.http.HttpMethod.GET,
                        "/api/matches/*/result").permitAll()
                // Prediction endpoints — always require login
                .requestMatchers("/api/predictions/**").authenticated()
                // Profile — requires login
                .requestMatchers("/api/profile/**").authenticated()
                // Everything else requires authentication
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
