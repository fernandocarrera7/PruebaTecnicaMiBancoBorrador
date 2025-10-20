package com.mibanco.quotes.logging;
import com.mibanco.quotes.controller.QuoteController;
import com.mibanco.quotes.model.*;
import com.mibanco.quotes.service.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;
import java.math.*;
import java.time.*;
import java.util.*;
import static org.mockito.ArgumentMatchers.any;
@WebFluxTest(controllers=QuoteController.class)
@Import({TraceFilter.class})
@TestPropertySource(properties="security.api-key=test-key")
public class TraceFilterTest {
    @Autowired WebTestClient webTestClient;
    @MockBean QuoteService service;
    @Test void echoIncomingTraceId(){
        UUID id=UUID.randomUUID();
        Mockito.when(service.quote(any(QuoteRequest.class))).thenReturn(Mono.just(QuoteResponse.builder().id(id).base(new BigDecimal("500.00")).total(new BigDecimal("500.00")).createdAt(Instant.now()).build()));
        webTestClient.post().uri("/api/v1/quotes/calculate").header("X-API-KEY","test-key").header("X-Trace-Id","abc-123").bodyValue(new QuoteRequest(){{

            setBrand("X"); setModel("Y"); setYear(2010); setUsage(Usage.PERSONAL); setDriverAge(30); }}).exchange().expectStatus().isOk().expectHeader().valueEquals("X-Trace-Id","abc-123");
    }

    @Test void setTraceIdWhenMissing(){
        UUID id=UUID.randomUUID();
        Mockito.when(service.quote(any(QuoteRequest.class))).thenReturn(Mono.just(QuoteResponse.builder().id(id).base(new BigDecimal("500.00")).total(new BigDecimal("500.00")).createdAt(Instant.now()).build()));
        webTestClient.post().uri("/api/v1/quotes/calculate").header("X-API-KEY","test-key").bodyValue(new QuoteRequest(){{
            setBrand("X"); setModel("Y"); setYear(2010); setUsage(Usage.PERSONAL); setDriverAge(30); }}).exchange().expectStatus().isOk().expectHeader().exists("X-Trace-Id"); }
}