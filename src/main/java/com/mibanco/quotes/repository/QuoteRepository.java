package com.mibanco.quotes.repository;
import com.mibanco.quotes.entity.*;
import java.util.*;
import org.springframework.data.repository.reactive.*;
public interface QuoteRepository extends ReactiveCrudRepository<QuoteEntity, UUID>{ }