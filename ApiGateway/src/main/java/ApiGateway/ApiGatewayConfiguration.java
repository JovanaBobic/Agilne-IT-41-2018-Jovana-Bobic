package ApiGateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfiguration {

    @Bean
    public RouteLocator gatewayRouter(RouteLocatorBuilder builder) {
        return builder
                .routes()
                .route(p -> p.path("/@Depaiva1997").uri("https://www.youtube.com"))
                .route(p -> p.path("/currency-exchange/**").uri("lb://CURRENCY-EXCHANGE"))
                .route(p -> p.path("/currency-conversion-feign/**").uri("lb://CURRENCY-CONVERSION"))
                .route(p -> p.path("/currency-conversion/**")
                        .filters(f -> f.rewritePath("/currency-conversion(?<segment>/?.*)", "/currency-conversion-feign${segment}"))
                        .uri("lb://CURRENCY-CONVERSION"))
                .route(p -> p.path("/users-service/**").uri("lb://USERS-SERVICE"))
                .route(p -> p.path("/bank-account/**").uri("lb://BANK-ACCOUNT"))
                .route(p -> p.path("/crypto-wallet/**").uri("lb://CRYPTO-WALLET"))
                .route(p -> p.path("/crypto-exchange/**").uri("lb://CRYPTO-EXCHANGE"))
                .route(p -> p.path("/crypto-conversion-feign/**").uri("lb://CRYPTO-CONVERSION"))
                .route(p -> p.path("/trade-service-feign/**").uri("lb://TRADE-SERVICE"))
                .route(p -> p.path("/transfer-service-feign/**").uri("lb://TRANSFER-SERVICE"))
                .build();
    }
}
