package com.pragma.bootcamp.infrastructure.adapters.persistenceadapter;

import com.pragma.bootcamp.domain.enums.TechnicalMessage;
import com.pragma.bootcamp.domain.exceptions.BusinessException;
import com.pragma.bootcamp.domain.exceptions.TechnicalException;
import com.pragma.bootcamp.domain.model.Bootcamp;
import com.pragma.bootcamp.domain.spi.BootcampPersistencePort;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.entity.BootcampEntity;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.mapper.BootcampEntityMapper;
import com.pragma.bootcamp.infrastructure.adapters.persistenceadapter.repository.BootcampRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class BootcampPersistenceAdapter implements BootcampPersistencePort {

    private final BootcampRepository repository;
    private final BootcampEntityMapper mapper;

    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        return repository.save(mapper.toEntity(bootcamp))
                .map(mapper::toModel)
                .onErrorMap(DataIntegrityViolationException.class, ex -> new BusinessException(TechnicalMessage.BOOTCAMP_ALREADY_EXISTS))
                .onErrorMap(ex -> !(ex instanceof BusinessException),
                        ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return repository.findByName(name)
                .map(entity -> true)
                .defaultIfEmpty(false)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Bootcamp> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Flux<Bootcamp> findAllByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Flux.empty();
        }
        return repository.findByIdIn(ids)
                .map(mapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    @Transactional
    public Mono<Void> deleteById(Long id) {
        return repository.deleteById(id)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Flux<Bootcamp> findAll() {
        return repository.findAll()
                .map(mapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Flux<Bootcamp> findAllPagedOrderByName(int page, int size, boolean ascending) {
        long offset = (long) page * size;
        Flux<BootcampEntity> source = ascending
                ? repository.findAllOrderByNameAsc(size, offset)
                : repository.findAllOrderByNameDesc(size, offset);
        return source
                .map(mapper::toModel)
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }

    @Override
    public Mono<Long> count() {
        return repository.count()
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR_IN_ADAPTERS));
    }
}
