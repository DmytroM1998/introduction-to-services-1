package com.epam.resource.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Keeps resource-service's inbound HTTP API public while the application uses
 * Spring Security's OAuth2 client support for outbound calls to storage.
 */
@Configuration
public class ResourceServiceSecurityConfig {

  @Bean
  public SecurityFilterChain resourceServiceSecurityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(authorize -> authorize
            .anyRequest().permitAll());
    return http.build();
  }
}
