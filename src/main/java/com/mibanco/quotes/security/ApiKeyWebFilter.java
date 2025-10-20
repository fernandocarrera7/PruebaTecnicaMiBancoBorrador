package com.mibanco.quotes.security;
import org.springframework.beans.factory.annotation.*;
import org.springframework.http.*;
import org.springframework.stereotype.*;
import org.springframework.web.server.*;
import reactor.core.publisher.*;

@Component
public class ApiKeyWebFilter implements WebFilter{

    @Value("${security.api-key}")
    String expected;

    @Override
    public Mono<Void> filter(ServerWebExchange ex, WebFilterChain chain){

        String k=ex.getRequest().getHeaders().getFirst("X-API-KEY");
        if(expected!=null && expected.equals(k)) return chain.filter(ex);
        ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return ex.getResponse().setComplete();
    }
}