package com.wingersoft.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AddUserHeadersFilter implements GatewayFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String userId = exchange.getAttribute("userId");
        Map<String, Object> realmAccess = exchange.getAttribute("realm_access");

        if (userId == null) {
            return chain.filter(exchange);
        }

        // Build new request with header
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(request->{
                    // Add user headers
                    request.header("X-User_ID", userId);

                    if (realmAccess != null){
                        @SuppressWarnings("unchecked")
                        List<String> roles = (List<String>) realmAccess.get("roles");

                        if (roles != null && !roles.isEmpty()){
                            String rolesStr = roles.stream().collect(Collectors.joining(","));
                            request.header("X-user-roles", rolesStr);
                        }
                    }

                    // Remove the original Authorisation header for security
                    request.headers(headers ->headers.remove("Authorisation"));
                })
                .build();

        return chain.filter(mutatedExchange);
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
