package com.epam.resource.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.core.OAuth2AccessToken;

import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StorageTokenManagerTest {

  private OAuth2AuthorizedClientManager clientManager;
  private StorageTokenManager storageTokenManager;

  @BeforeEach
  void setUp() {
    clientManager = mock(OAuth2AuthorizedClientManager.class);
    storageTokenManager = new StorageTokenManager(clientManager, "configured-storage-client");
  }

  @Test
  void fetchInitialTokenAndRefresh_replacesCurrentToken() {
    OAuth2AuthorizedClient initialClient = authorizedClient("initial-token");
    OAuth2AuthorizedClient refreshedClient = authorizedClient("refreshed-token");
    when(clientManager.authorize(any()))
        .thenReturn(initialClient, refreshedClient);

    storageTokenManager.fetchInitialToken();
    assertThat(storageTokenManager.getToken()).isEqualTo("initial-token");

    storageTokenManager.refreshToken();
    assertThat(storageTokenManager.getToken()).isEqualTo("refreshed-token");
    org.mockito.ArgumentCaptor<OAuth2AuthorizeRequest> request = forClass(OAuth2AuthorizeRequest.class);
    verify(clientManager, times(2)).authorize(request.capture());
    assertThat(request.getAllValues())
        .extracting(OAuth2AuthorizeRequest::getClientRegistrationId)
        .containsOnly("configured-storage-client");
  }

  @Test
  void getToken_beforeInitialization_failsExplicitly() {
    assertThatThrownBy(storageTokenManager::getToken)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("not been initialized");
  }

  private static OAuth2AuthorizedClient authorizedClient(String tokenValue) {
    OAuth2AccessToken accessToken = new OAuth2AccessToken(
        OAuth2AccessToken.TokenType.BEARER,
        tokenValue,
        Instant.now(),
        Instant.now().plusSeconds(120),
        Set.of("ROLE_USER"));

    OAuth2AuthorizedClient authorizedClient = mock(OAuth2AuthorizedClient.class);
    when(authorizedClient.getAccessToken()).thenReturn(accessToken);
    return authorizedClient;
  }
}
