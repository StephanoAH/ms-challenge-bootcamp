package com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.repository;

import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface BootcampRepository extends ReactiveCrudRepository<BootcampEntity, Long> {

    Mono<BootcampEntity> findByName(String name);

    Flux<BootcampEntity> findByIdIn(Collection<Long> ids);

    @Query("SELECT id, name, description, launch_date, duration FROM bootcamps ORDER BY name ASC LIMIT :limit OFFSET :offset")
    Flux<BootcampEntity> findAllOrderByNameAsc(int limit, long offset);

    @Query("SELECT id, name, description, launch_date, duration FROM bootcamps ORDER BY name DESC LIMIT :limit OFFSET :offset")
    Flux<BootcampEntity> findAllOrderByNameDesc(int limit, long offset);
}
