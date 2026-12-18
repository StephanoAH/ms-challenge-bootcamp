package com.pragma.bootcamp.domain.spi;

import com.pragma.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface BootcampPersistencePort {
    Mono<Bootcamp> save(Bootcamp bootcamp);
    Mono<Boolean> existsByName(String name);
    Mono<Bootcamp> findById(Long id);
    Flux<Bootcamp> findAllByIds(List<Long> ids);
    Mono<Void> deleteById(Long id);
    Flux<Bootcamp> findAll();
    Flux<Bootcamp> findAllPagedOrderByName(int page, int size, boolean ascending);
    Mono<Long> count();
}
