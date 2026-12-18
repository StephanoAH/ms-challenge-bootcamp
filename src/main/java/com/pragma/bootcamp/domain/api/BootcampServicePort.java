package com.pragma.bootcamp.domain.api;

import com.pragma.bootcamp.domain.model.Bootcamp;
import com.pragma.bootcamp.domain.model.PageResult;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface BootcampServicePort {
    Mono<Bootcamp> registerBootcamp(Bootcamp bootcamp, String messageId);
    Mono<PageResult<Bootcamp>> listBootcamps(int page, int size, String sortBy, String sortDirection, String messageId);
    Mono<Bootcamp> getBootcampById(Long id, String messageId);
    Flux<Bootcamp> getBootcampsByIds(List<Long> ids);
    Mono<Void> deleteBootcamp(Long id, String messageId);
}
