package com.mf.auth_server.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.util.UUID;

@Configuration
public class AuthServerConfig {

  /**
   * Applies the default Authorization Server security (token endpoint, JWKS endpoint, etc)
   * and exposes them over HTTP.
   */
  @Bean
  @Order(Ordered.HIGHEST_PRECEDENCE)
  public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
    OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
        new OAuth2AuthorizationServerConfigurer();
    http
        .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
        .with(authorizationServerConfigurer, Customizer.withDefaults())
        .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated());
    return http.build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  /**
   * Two clients, both using client_credentials:
   * - resource-service-client - machine-to-machine, used internally by resource-service
   * to call GET /storages.
   * - postman-client - for HTTP client testing of storage. The caller picks which scope 
   * to request (ROLE_USER or ROLE_ADMIN).
   */
  @Bean
  public RegisteredClientRepository registeredClientRepository(
      @Value("${auth-server.token.access-token-ttl-seconds}") long accessTokenTtlSeconds,
      @Value("${auth-server.client.resource-service.secret}") String resourceServiceClientSecret,
      @Value("${auth-server.client.postman.secret}") String postmanClientSecret,
      PasswordEncoder passwordEncoder) {
    TokenSettings shortLivedToken = TokenSettings.builder()
        .accessTokenTimeToLive(Duration.ofSeconds(accessTokenTtlSeconds))
        .build();

    RegisteredClient resourceServiceClient = RegisteredClient
        .withId(UUID.randomUUID().toString())
        .clientId("resource-service-client")
        .clientSecret(passwordEncoder.encode(resourceServiceClientSecret))
        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
        .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
        .scope("ROLE_USER")
        .tokenSettings(shortLivedToken)
        .build();

    RegisteredClient postmanClient = RegisteredClient
        .withId(UUID.randomUUID().toString())
        .clientId("postman-client")
        .clientSecret(passwordEncoder.encode(postmanClientSecret))
        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
        .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
        .scope("ROLE_USER")
        .scope("ROLE_ADMIN")
        .tokenSettings(shortLivedToken)
        .build();

    return new InMemoryRegisteredClientRepository(resourceServiceClient, postmanClient);
  }

  /**
   * RSA key pair generated fresh on every startup.
   * The public half is exposed at /oauth2/jwks so resource servers (storage) can verify tokens.
   */
  @Bean
  public JWKSource<SecurityContext> jwkSource() {
    try {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
      generator.initialize(2048);
      KeyPair keyPair = generator.generateKeyPair();

      RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
      RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

      RSAKey rsaKey = new RSAKey.Builder(publicKey)
          .privateKey(privateKey)
          .keyID(UUID.randomUUID().toString())
          .build();

      return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    } catch (Exception e) {
      throw new IllegalStateException("Failed to generate RSA key pair for JWK source", e);
    }
  }

  /**
   * Exposes the issuer URI (read from application.properties) as the Authorization Server metadata.
   * Resource servers use this to auto-discover the JWKS endpoint.
   */
  @Bean
  public AuthorizationServerSettings authorizationServerSettings(
      @Value("${spring.security.oauth2.authorizationserver.issuer}") String issuer) {
    return AuthorizationServerSettings.builder()
        .issuer(issuer)
        .build();
  }
}
