package dev.d76.authx.security.autoconfigure;

import dev.d76.authx.security.filter.JwtAuthFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Reusable Spring Security configurer for AuthX JWT validation.
 *
 * Apply to a custom SecurityFilterChain:
 * <pre>
 * {@code
 * @Bean
 * SecurityFilterChain filterChain(HttpSecurity http,
 *         AuthxHttpConfigurer authx) {
 *     return http
 *         .csrf(AbstractHttpConfigurer::disable)
 *         .with(authx, Customizer.withDefaults())
 *         .authorizeHttpRequests(req -> req
 *             .requestMatchers("/public/**").permitAll()
 *             .anyRequest().authenticated())
 *         .build();
 * }
 * }
 * </pre>
 */
public class AuthxHttpConfigurer
        extends AbstractHttpConfigurer<AuthxHttpConfigurer, HttpSecurity> {

    private final JwtAuthFilter jwtAuthFilter;

    AuthxHttpConfigurer(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Override
    public void configure(HttpSecurity http) {
        http.sessionManagement(sm -> sm
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class);
    }
}
