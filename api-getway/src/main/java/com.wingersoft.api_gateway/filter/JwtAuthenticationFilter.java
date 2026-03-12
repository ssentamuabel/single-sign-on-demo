package com.wingersoft.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GatewayFilter, Ordered {
    @Override
    public int getOrder() {
        return -1;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(context ->context.getAuthentication())
                .cast(JwtAuthenticationToken.class)
                .flatMap(authentication->{

                    Jwt jwt = authentication.getToken();

                    // Extract User Info from JWT
                    String userId = jwt.getSubject();
                    String username = jwt.getClaimAsString("preferred_username");
                    Object realmAccess = jwt.getClaim("realm_access");

                    exchange.getAttributes().put("userId", userId);
                    exchange.getAttributes().put("username", username);
                    exchange.getAttributes().put("realm_access", realmAccess);


                    return chain.filter(exchange);
                })
                .switchIfEmpty(Mono.defer(()->{
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }));
    }
}
