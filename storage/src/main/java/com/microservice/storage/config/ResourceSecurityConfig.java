package com.microservice.storage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;

/**
 * Protects storage operations with stateless bearer-token authentication.
 *
 * The issuer URI in application.properties configures JWT signature and issuer
 * validation. Requests without a valid token are rejected before reaching the
 * controllers.
 */
@Configuration
@EnableWebSecurity
public class ResourceSecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/actuator/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/storages/**").hasAnyRole("ADMIN", "USER")
            .requestMatchers(HttpMethod.POST, "/storages/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/storages/**").hasRole("ADMIN")
            .anyRequest().authenticated())
        .oauth2ResourceServer(oauth2 -> oauth2
            .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
    return http.build();
  }

  /*
   * The authorization server puts client scopes in the JWT "roles" claim. The logic checks
   * for Spring Security's ROLE_ prefix and adds it if it's missing.
   */
  private JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {
      List<String> roles = jwt.getClaimAsStringList("roles");
      if (roles == null) {
        return List.of();
      }
      return roles.stream()
          .<GrantedAuthority>map(role -> new SimpleGrantedAuthority(
              role.startsWith("ROLE_") ? role : "ROLE_" + role))
          .toList();
    });
    return converter;
  }
}
