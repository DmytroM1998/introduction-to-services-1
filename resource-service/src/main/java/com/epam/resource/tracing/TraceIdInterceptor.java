package com.epam.resource.tracing;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TraceIdInterceptor implements ClientHttpRequestInterceptor {

  private final TraceContext traceContext;

  @Override
  public ClientHttpResponse intercept(
      HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
    String traceId = traceContext.getTraceId();
    if (traceId != null && !traceId.isBlank()) {
      request.getHeaders().set(TraceContext.HTTP_HEADER_TRACE_ID, traceId);
    }
    return execution.execute(request, body);
  }
}
