package com.mibanco.quotes.logging;

import org.slf4j.MDC;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component public class TraceFilter implements WebFilter {
  public static final String TRACE_ID="traceId"; public static final String TRACE_HEADER="X-Trace-Id";
  @Override public Mono<Void> filter(ServerWebExchange ex, WebFilterChain chain){
    ServerHttpRequest req=ex.getRequest();
    String incoming=req.getHeaders().getFirst(TRACE_HEADER);
    String traceId=(incoming!=null && !incoming.isBlank())?incoming:UUID.randomUUID().toString();
    ex.getResponse().getHeaders().add(TRACE_HEADER, traceId);
    return chain.filter(ex).contextWrite(ctx->ctx.put(TRACE_ID, traceId)).doFirst(()->MDC.put(TRACE_ID, traceId)).doFinally(sig->MDC.remove(TRACE_ID));
  }
}