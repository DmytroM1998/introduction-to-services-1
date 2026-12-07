package com.epam.resource.tracing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;

class TraceIdInterceptorTest {

  private final TraceContext traceContext = new TraceContext("resource-service");
  private final TraceIdInterceptor interceptor = new TraceIdInterceptor(traceContext);

  @AfterEach
  void clearTraceContext() {
    traceContext.clear();
  }

  @Test
  void intercept_propagatesCurrentTraceId() throws Exception {
    traceContext.initTraceId("trace-123");
    HttpRequest request = mock(HttpRequest.class);
    HttpHeaders headers = new HttpHeaders();
    when(request.getHeaders()).thenReturn(headers);
    ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);
    when(execution.execute(request, new byte[0])).thenReturn(mock(ClientHttpResponse.class));

    interceptor.intercept(request, new byte[0], execution);

    assertThat(headers.getFirst(TraceContext.HTTP_HEADER_TRACE_ID)).isEqualTo("trace-123");
  }

  @Test
  void intercept_withoutCurrentTraceId_doesNotAddHeader() throws Exception {
    HttpRequest request = mock(HttpRequest.class);
    HttpHeaders headers = new HttpHeaders();
    when(request.getHeaders()).thenReturn(headers);
    ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);
    when(execution.execute(request, new byte[0])).thenReturn(mock(ClientHttpResponse.class));

    interceptor.intercept(request, new byte[0], execution);

    assertThat(headers.containsKey(TraceContext.HTTP_HEADER_TRACE_ID)).isFalse();
  }
}
