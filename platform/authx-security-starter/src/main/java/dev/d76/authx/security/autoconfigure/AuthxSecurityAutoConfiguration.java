package dev.d76.authx.security.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.d76.authx.security.filter.JwtAuthFilter;
import dev.d76.authx.security.token.JwtVerifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@AutoConfiguration
@ConditionalOnWebApplication
@ConditionalOnProperty(prefix = "authx.jwt", name = "public-key")
@EnableConfigurationProperties(AuthxSecurityProperties.class)
public class AuthxSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    JwtVerifier jwtVerifier(AuthxSecurityProperties props) {
        return new JwtVerifier(
                props.getJwt().getPublicKey(),
                props.getJwt().getIssuer(),
                props.getJwt().getClockSkewSeconds());
    }

    @Bean
    @ConditionalOnMissingBean
    JwtAuthFilter jwtAuthFilter(
            JwtVerifier verifier,
            ObjectMapper objectMapper) {
        return new JwtAuthFilter(verifier, objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    AuthxHttpConfigurer authxHttpConfigurer(JwtAuthFilter filter) {
        return new AuthxHttpConfigurer(filter);
    }

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    SecurityFilterChain authxSecurityFilterChain(
            HttpSecurity http,
            AuthxHttpConfigurer configurer) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .with(configurer, Customizer.withDefaults())
                .authorizeHttpRequests(req -> req
                        .anyRequest().authenticated())
                .build();
    }
}
