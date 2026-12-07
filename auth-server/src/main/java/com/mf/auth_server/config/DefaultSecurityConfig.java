package com.mf.auth_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class DefaultSecurityConfig {

  /**
   * Default SecurityFilterChain for the auth-server's own web layer.
   *
   * The Authorization Server endpoints (/oauth2/token, /oauth2/jwks) are handled by the
   * SecurityFilterChain in AuthServerConfig. This chain covers everything else: in practice the only
   * thing it needs to do for a client_credentials-only server is permit all requests so that
   * the token endpoint (already secured by the AuthServer) stays reachable without a login page.
   */
  @Bean
  public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
        .formLogin(withDefaults());
    return http.build();
  }
}
