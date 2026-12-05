package com.epam.resource.security;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;

/**
 * Obtains and keeps the machine token that resource-service uses when calling
 * the protected storage service. The first token is fetched during startup,
 * and a scheduled refresh keeps the token ready before it is needed. The token
 * is held only in memory and is never written to logs.
 */
@Slf4j
@Component
public class StorageTokenManager {

  private static final String PRINCIPAL_NAME = "resource-service";

  private final OAuth2AuthorizedClientManager clientManager;
  private final String clientRegistrationId;
  private volatile String currentToken;

  public StorageTokenManager(
      OAuth2AuthorizedClientManager clientManager,
      @Value("${spring.security.oauth2.client.registration.resource-service-client.client-id}")
      String clientRegistrationId) {
    this.clientManager = clientManager;
    this.clientRegistrationId = clientRegistrationId;
  }

  /**
   * IllegalStateException thrown underneath prevents the service from reporting a successful startup while it is
   * unable to make authenticated storage requests.
   */
  @PostConstruct
  public void fetchInitialToken() {
    currentToken = fetchToken();
    log.info("Initial storage token fetched");
  }
  
  @Scheduled(fixedRate = 15_000)
  public void refreshToken() {
    currentToken = fetchToken();
    log.debug("Storage token refreshed");
  }

  /**
   * Returns the most recently acquired token for an outbound storage request.
   * An explicit failure is raised rather than sending a request without bearer
   * authentication if the token has not yet been initialized.
   */
  public String getToken() {
    String token = currentToken; //because it's a volatile var
    if (token == null) {
      throw new IllegalStateException("Storage access token has not been initialized");
    }
    return token;
  }

  private String fetchToken() {
    OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest
        .withClientRegistrationId(clientRegistrationId)
        .principal(PRINCIPAL_NAME)
        .build();
    OAuth2AuthorizedClient client = clientManager.authorize(request);
    if (client == null || client.getAccessToken() == null) {
      throw new IllegalStateException("Authorization server did not provide a storage access token");
    }
    return client.getAccessToken().getTokenValue();
  }

  /**
   * TODO: Peer review experience
   * Can be done like that: intercept each request to /storages endpoints and attach
   * Bearer auth header to it.
   */
//  @RequiredArgsConstructor
//  public class BearerTokenFeignInterceptor implements RequestInterceptor {
//
//    private static final String REGISTRATION_ID = "storage-service";
//
//    private final OAuth2AuthorizedClientManager authorizedClientManager;
//
//    @Override
//    public void apply(RequestTemplate template) {
//      OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest.withClientRegistrationId(REGISTRATION_ID)
//          .principal(REGISTRATION_ID)
//          .build();
//      OAuth2AuthorizedClient client = authorizedClientManager.authorize(request);
//      if (client != null) {
//        template.header(HttpHeaders.AUTHORIZATION, "Bearer " + client.getAccessToken().getTokenValue());
//      }
//    }
//  }
}
