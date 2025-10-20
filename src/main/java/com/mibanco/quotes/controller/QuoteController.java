package com.mibanco.quotes.controller;
import com.mibanco.quotes.model.*;
import com.mibanco.quotes.service.*;
import jakarta.validation.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.*;
import java.util.*;
@RestController
@RequestMapping("/api/v1/quotes")
@RequiredArgsConstructor
public class QuoteController{
    private final QuoteService service;

    @PostMapping("/calculate")
    @ResponseStatus(HttpStatus.OK)
    public Mono<QuoteResponse> calculate(@Valid @RequestBody Mono<QuoteRequest> body){

        return body.flatMap(service::quote);
    }

    @GetMapping("/{id}") public Mono<QuoteResponse> get(@PathVariable UUID id){

        return service.findById(id);}

}