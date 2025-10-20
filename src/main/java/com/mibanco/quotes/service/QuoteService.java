package com.mibanco.quotes.service;
import com.fasterxml.jackson.databind.*;
import com.mibanco.quotes.entity.*;
import com.mibanco.quotes.logging.TraceFilter;
import com.mibanco.quotes.model.*;
import com.mibanco.quotes.repository.*;
import lombok.*;
import org.apache.commons.codec.digest.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.redis.core.*;
import org.springframework.stereotype.*;
import reactor.core.publisher.*;
import java.math.*;
import java.time.*;
import java.util.*;
@Service @RequiredArgsConstructor
public class QuoteService{

    private static final Logger log= LoggerFactory.getLogger(QuoteService.class);
    private static final BigDecimal BASE=new BigDecimal("500.00");
    private final QuoteRepository repo;
    private final ReactiveStringRedisTemplate redis;
    private final ObjectMapper mapper;
    private String cacheKey(QuoteRequest r){
        try{
            return "quote:"+DigestUtils
                    .sha256Hex(mapper.writeValueAsBytes(r));
        }catch(Exception e)
        {throw new RuntimeException(e);
        }
    }
    public Mono<QuoteResponse> quote(QuoteRequest r){
        final String key=cacheKey(r);
        return redis.opsForValue()
                .get(key)
                .doOnNext(j->log.debug("Cache HIT key={} traceId={}", key, MDC.get(TraceFilter.TRACE_ID)))
                .flatMap(j->Mono.fromCallable(()->mapper.readValue(j, QuoteResponse.class)))
                .switchIfEmpty(Mono.defer(()->{
                    log.debug("Cache MISS key={} traceId={}", key, MDC.get(TraceFilter.TRACE_ID));
                    return computeAndPersist(r)
                            .flatMap(resp->redis
                                    .opsForValue()
                                    .set(key, unchecked(()->mapper.writeValueAsString(resp)), Duration.ofMinutes(5))
                                    .doOnNext(b->log.debug("Cache SET key={} ttl=300s traceId={}", key, MDC.get(TraceFilter.TRACE_ID)))
                                    .thenReturn(resp));
                }));

    }

    public Mono<QuoteResponse> findById(java.util.UUID id){
        log.debug("Find by id={} traceId={}", id, MDC.get(TraceFilter.TRACE_ID));
        return repo.findById(id)
                .map(e->QuoteResponse.builder()
                        .id(e.getId())
                        .base(e.getBasePrice())
                        .total(e.getTotal())
                        .createdAt(e.getCreatedAt().atOffset(ZoneOffset.UTC).toInstant())
                        .adjustments(new java.util.ArrayList<>())
                        .build());

    }

    private Mono<QuoteResponse> computeAndPersist(QuoteRequest r){
        java.util.List<Adjustment> adjs=new java.util.ArrayList<>();

        if(r.getYear()>2015) adjs.add(adj("Año > 2015",0.15));
        if(r.getUsage()==Usage.CARGA) adjs.add(adj("Uso CARGA",0.10));
        if(r.getDriverAge()>50) adjs.add(adj("Edad > 50",-0.05));

        String b=r.getBrand().trim().toUpperCase();
        if(b.equals("BMW")) adjs.add(adj("Marca BMW",0.20));
        else if(b.equals("AUDI")) adjs.add(adj("Marca Audi",0.10));

        BigDecimal sum=adjs.stream()
                .map(Adjustment::getPercent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal total=BASE
                .multiply(BigDecimal.ONE.add(sum))
                .setScale(2, java.math.RoundingMode.HALF_UP);

        QuoteEntity e=QuoteEntity.builder()
                .brand(r.getBrand())
                .model(r.getModel())
                .year(r.getYear())
                .usage(r.getUsage().name())
                .driverAge(r.getDriverAge())
                .basePrice(BASE).total(total)
                .adjYear(amountOf(adjs,"Año > 2015"))
                .adjUsage(amountOf(adjs,"Uso CARGA"))
                .adjAge(amountOf(adjs,"Edad > 50"))
                .adjBrand(amountOf(adjs,"Marca BMW")
                        .add(amountOf(adjs,"Marca Audi")))
                .createdAt(LocalDateTime.now(ZoneOffset.UTC))
                .build();
        log.debug("Persisting quote brand={} model={} total={} traceId={}", r.getBrand(), r.getModel(), total, MDC.get(TraceFilter.TRACE_ID));

        return repo.save(e)
                .map(s->QuoteResponse.builder()
                        .id(s.getId())
                        .base(BASE)
                        .adjustments(adjs)
                        .total(total)
                        .createdAt(s.getCreatedAt().atOffset(ZoneOffset.UTC).toInstant())
                        .build());

    }

    private Adjustment adj(String reason,double pct){

        BigDecimal p=BigDecimal.valueOf(pct);

        return Adjustment.builder()
                .reason(reason)
                .percent(p)
                .amount(BASE.multiply(p)
                        .setScale(2, java.math.RoundingMode.HALF_UP))
                .build();
    }

    private BigDecimal amountOf(java.util.List<Adjustment> a,String reason){

        return a.stream()
                .filter(x->x.getReason().equals(reason))
                .map(Adjustment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static <T> T unchecked(java.util.concurrent.Callable<T> c){
        try{
            return c.call();

        }catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }
}