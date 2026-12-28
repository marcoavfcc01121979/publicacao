package com.marcoavfcc.publicacao.config;


import io.github.resilience4j.core.registry.RegistryEventConsumer;
import io.github.resilience4j.core.registry.EntryRemovedEvent;
import io.github.resilience4j.core.registry.EntryReplacedEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.core.registry.EntryAddedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class CircuitBreakConfig {

    @Bean
    public RegistryEventConsumer<CircuitBreaker> getLog() {
        return new RegistryEventConsumer<CircuitBreaker>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<CircuitBreaker> addedEntry) {
                addedEntry.getAddedEntry().getEventPublisher()
                        .onStateTransition(event -> log.info("Circuit Breaker '{}' state transition: {}",   
                                addedEntry.getAddedEntry().getName(), event.getStateTransition()));                
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<CircuitBreaker> removedEntry) {
                log.info("Circuit Breaker removed: {}", removedEntry.getRemovedEntry().getName());
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<CircuitBreaker> replacedEntry) {
                log.info("Circuit Breaker replaced: {}", replacedEntry.getNewEntry().getName());
            }
        };  
    }
}
