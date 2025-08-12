package ke.or.bristolpark.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.WebFilter;
import reactor.core.publisher.Mono;

@SpringBootApplication
public class BristolparkHmisApplication  {

	public static void main(String[] args) {
		SpringApplication.run(BristolparkHmisApplication.class, args);
	}

	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {

		return builder.routes()
				.route("AUTH-SERVICE", r -> r.path("/api/v1/auth/**").
						or().path("/api/v1/profile/**")
						.uri("http://localhost:9000"))
				.route("APPOINTMENT-SERVICE", r -> r.path("/api/v1/appointment/**")
						.uri("http://localhost:9001"))
				.route("REPORTING-SERVICE", r -> r.path("/api/v1/reports/**")
						.uri("http://localhost:9004"))
				.route("PATIENT-SERVICE", r -> r.path("/api/v1/patients/**")
						.uri("http://localhost:9005"))
				.route("PHARMACY-SERVICE", r -> r.path("/api/v1/pharmacy/**")
						.uri("http://localhost:9006"))
				.route("ACCOUNTING-SERVICE", r -> r.path("/api/v1/accounting/**")
						.uri("http://localhost:9007"))
				.route("MANAGEMENT-SERVICE", r -> r.path("/api/v1/administration/**").or()
						.path("/api/v1/payroll/**")
						.uri("http://localhost:9008"))
				.route("ALL-SERVICE", r -> r.path("/api/v1/**")
						.uri("http://localhost:9009"))
				.build();
	}

	@Bean
	public WebFilter corsFilter() {

		return (exchange, chain) -> {
			ServerHttpRequest request = exchange.getRequest();
			HttpHeaders headers = request.getHeaders();

			//System.out.println("headers.getOrigin(): "+headers.getOrigin());
			ServerHttpResponse response = exchange.getResponse();

			if(headers.getOrigin() != null) {
				String origin = headers.getOrigin();

				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin);
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, PUT, DELETE, OPTIONS"); // Add allowed methods
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Authorization, Content-Type, Content-Encoding"); // Add allowed headers (or specific ones)
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"); // If you need credentials (cookies, Authorization header)
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"); // Optional: Cache preflight response for 1 hour

			} else {

				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://192.168.0.16:9091");
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, PUT, DELETE, OPTIONS"); // Add allowed methods
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Authorization, Content-Type, Content-Encoding"); // Add allowed headers (or specific ones)
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"); // If you need credentials (cookies, Authorization header)
				response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"); // Optional: Cache preflight response for 1 hour

			}

			if (request.getMethod() == HttpMethod.OPTIONS) {
				response.setStatusCode(HttpStatus.OK);
				return Mono.empty();
			}

			return chain.filter(exchange);
		};
	}


}
