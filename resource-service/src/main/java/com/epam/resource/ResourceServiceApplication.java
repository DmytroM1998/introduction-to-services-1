package com.epam.resource;

import com.epam.resource.tracing.TraceIdInterceptor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableScheduling
public class ResourceServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ResourceServiceApplication.class, args);
	}

	@LoadBalanced
	@Primary
	@Bean
	public RestTemplate getRestTemplate(TraceIdInterceptor traceIdInterceptor) {
		RestTemplate restTemplate = new RestTemplate();
		restTemplate.getInterceptors().add(traceIdInterceptor);
		return restTemplate;
		// can be done like that:
		//        return RestClient.builder()
		//                .requestInterceptor((request, body, execution) -> {
		//                    String traceId = MDC.get(TracingConstants.TRACE_ID_MDC_KEY);
		//                    if (traceId != null) {
		//                        request.getHeaders().add(TracingConstants.TRACE_ID_HEADER, traceId);
		//                    }
		//                    return execution.execute(request, body);
		//                });
	}

}
