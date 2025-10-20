package com.mibanco.quotes.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mibanco.quotes.entity.QuoteEntity;
import com.mibanco.quotes.model.*;
import com.mibanco.quotes.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.data.redis.core.*;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import java.math.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
public class QuoteServiceTest {
    QuoteRepository repo;
    ReactiveStringRedisTemplate redis;
    ReactiveValueOperations<String,String> ops;
    ObjectMapper mapper;
    QuoteService service;
    @BeforeEach void setup(){
        repo=mock(QuoteRepository.class);
        redis=mock(ReactiveStringRedisTemplate.class);
        ops=mock(ReactiveValueOperations.class);
        when(redis.opsForValue()).thenReturn(ops);
        mapper=new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        service=new QuoteService(repo, redis, mapper);
    }
    @Test void computeAndCacheOnMiss(){
        when(ops.get(anyString())).thenReturn(Mono.empty());
        UUID id=UUID.randomUUID();
        when(repo.save(any()))
                .thenAnswer(inv->{ QuoteEntity e=inv.getArgument(0);
                    e.setId(id);
                    e.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));
                    return Mono.just(e);
                });
        when(ops.set(anyString(), anyString(), any()))
                .thenReturn(Mono.just(true));

        QuoteRequest r=new QuoteRequest();
        r.setBrand("BMW"); r.setModel("X3");
        r.setYear(2018); r.setUsage(Usage.CARGA);
        r.setDriverAge(55);
        StepVerifier.create(service.quote(r))
                .assertNext(resp->{ assertEquals(new BigDecimal("700.00"), resp.getTotal());
                    assertEquals(id, resp.getId()); })
                .verifyComplete();
        verify(ops).get(anyString());
        verify(repo).save(any(QuoteEntity.class));
        verify(ops).set(anyString(), anyString(), any());
    }
    @Test void returnFromCacheOnHit() throws Exception {
        UUID id=UUID.randomUUID(); QuoteResponse cached=QuoteResponse.builder().id(id).base(new BigDecimal("500.00")).total(new BigDecimal("650.00")).createdAt(Instant.now()).build();
        String json = new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS).writeValueAsString(cached);
        when(ops.get(anyString())).thenReturn(Mono.just(json));
        QuoteRequest r=new QuoteRequest(); r.setBrand("AUDI"); r.setModel("A4"); r.setYear(2016); r.setUsage(Usage.PERSONAL); r.setDriverAge(40);
        StepVerifier.create(service.quote(r)).expectNextMatches(resp->resp.getId().equals(id) && resp.getTotal().equals(new BigDecimal("650.00"))).verifyComplete();
        verify(repo, never()).save(any()); verify(ops, never()).set(anyString(), anyString(), any()); }

    @Test void findById_found(){
        java.util.UUID id=java.util.UUID.randomUUID();
        com.mibanco.quotes.entity.QuoteEntity e = com.mibanco.quotes.entity.QuoteEntity.builder()
                .id(id).basePrice(new java.math.BigDecimal("500.00")).total(new java.math.BigDecimal("650.00"))
                .createdAt(java.time.LocalDateTime.of(2024,7,1,10,0,0)).build();
        when(repo.findById(id)).thenReturn(reactor.core.publisher.Mono.just(e));
        reactor.test.StepVerifier.create(service.findById(id))
                .assertNext(resp->{
                    org.junit.jupiter.api.Assertions.assertEquals(id, resp.getId());
                    org.junit.jupiter.api.Assertions.assertEquals(new java.math.BigDecimal("500.00"), resp.getBase());
                    org.junit.jupiter.api.Assertions.assertEquals(new java.math.BigDecimal("650.00"), resp.getTotal());
                    org.junit.jupiter.api.Assertions.assertEquals(e.getCreatedAt().atZone(java.time.ZoneOffset.UTC).toInstant(), resp.getCreatedAt());
                }).verifyComplete();
        verify(repo).findById(id);
        verifyNoMoreInteractions(repo);
    }

    @Test void findById_notFound(){
        java.util.UUID id=java.util.UUID.randomUUID();
        when(repo.findById(id)).thenReturn(reactor.core.publisher.Mono.empty());
        reactor.test.StepVerifier.create(service.findById(id)).verifyComplete();
        verify(repo).findById(id);
        verifyNoMoreInteractions(repo);
    }
}