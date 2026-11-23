package com.epam.resource;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class ResourceServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ResourceServiceApplication.class, args);
	}

	@LoadBalanced
	@Primary
	@Bean
	public RestTemplate getRestTemplate() {
		return new RestTemplate();
		// could have been done like that:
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
