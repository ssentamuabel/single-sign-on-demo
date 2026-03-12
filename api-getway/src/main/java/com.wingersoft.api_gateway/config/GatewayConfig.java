package com.wingersoft.api_gateway.config;

import com.wingersoft.api_gateway.filter.AddUserHeadersFilter;
import com.wingersoft.api_gateway.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {


    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Autowired
    private AddUserHeadersFilter addUserHeadersFilter;


    public RouteLocator customRouteLocator(RouteLocatorBuilder builder){
        return builder.routes()
                // Route to Order Service
                .route("order-service", r-> r
                        .path("/api/orders/***")
                        .filters(f -> f
                                .filter(jwtAuthFilter)
                                .filter(addUserHeadersFilter)
                        )
                        .uri("http://localhost:8082")
                ).build();

//                // Route to Payment Service
//                .route("payment-service", r->r
//                        .path("/api/payments/**")
//                        .filters(f-> f
//                                .filter(jwtAuthFilter)
//                                .filter(addUserHeadersFilter)
//                        )
//                        .uri("http://localhost:")
//                )
    }


    
}
