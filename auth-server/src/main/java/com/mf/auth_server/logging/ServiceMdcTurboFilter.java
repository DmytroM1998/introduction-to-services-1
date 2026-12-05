package com.mf.auth_server.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.turbo.TurboFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.slf4j.MDC;
import org.slf4j.Marker;

/**
 * Adds the auth-server service name to each log event's MDC before the
 * Elasticsearch appender serializes it. The shared Grafana dashboard filters
 * log documents by the service field, while auth-server does not have the
 * request tracing filter used by resource-service to populate that field.
 */
public class ServiceMdcTurboFilter extends TurboFilter {

  private String serviceName = "auth-server";

  public void setServiceName(String serviceName) {
    this.serviceName = serviceName;
  }

  @Override
  public FilterReply decide(
      Marker marker,
      Logger logger,
      Level level,
      String format,
      Object[] params,
      Throwable throwable) {
    MDC.put("service", serviceName);
    return FilterReply.NEUTRAL;
  }
}
