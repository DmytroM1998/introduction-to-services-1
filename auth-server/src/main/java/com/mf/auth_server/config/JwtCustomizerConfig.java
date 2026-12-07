package com.mf.auth_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.Set;

@Configuration
public class JwtCustomizerConfig {

  /**
   * This bean lets 'storage' read roles from the token, because Spring Authorization Server 
   * doesn't copy the client's granted 'scopes' into a 'roles' claim. 
   * 
   * For client_credentials, principal is the OAuth2ClientAuthenticationToken.
   * scopes are already in the "scope" claim, but here, they get mirrored as "roles"
   */
  @Bean
  public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {
    return context -> {
      if (context.getTokenType() == OAuth2TokenType.ACCESS_TOKEN) {
        Set<String> scopes = context.getAuthorizedScopes();
        context.getClaims().claim("roles", scopes);
      }
    };
  }
}
