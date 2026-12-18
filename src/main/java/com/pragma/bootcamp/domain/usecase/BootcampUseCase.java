package com.pragma.bootcamp.domain.usecase;

import com.pragma.bootcamp.domain.api.BootcampServicePort;
import com.pragma.bootcamp.domain.constants.Constants;
import com.pragma.bootcamp.domain.enums.TechnicalMessage;
import com.pragma.bootcamp.domain.exceptions.BusinessException;
import com.pragma.bootcamp.domain.model.Bootcamp;
import com.pragma.bootcamp.domain.model.CapabilitySummary;
import com.pragma.bootcamp.domain.model.PageResult;
import com.pragma.bootcamp.domain.spi.BootcampPersistencePort;
import com.pragma.bootcamp.domain.spi.CapabilityGatewayPort;
import com.pragma.bootcamp.domain.spi.ReportGatewayPort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BootcampUseCase implements BootcampServicePort {

    private final BootcampPersistencePort bootcampPersistencePort;
    private final CapabilityGatewayPort capabilityGatewayPort;
    private final ReportGatewayPort reportGatewayPort;

    public BootcampUseCase(BootcampPersistencePort bootcampPersistencePort,
                           CapabilityGatewayPort capabilityGatewayPort,
                           ReportGatewayPort reportGatewayPort) {
        this.bootcampPersistencePort = bootcampPersistencePort;
        this.capabilityGatewayPort = capabilityGatewayPort;
        this.reportGatewayPort = reportGatewayPort;
    }

    @Override
    public Mono<Bootcamp> registerBootcamp(Bootcamp bootcamp, String messageId) {
        return validateBootcamp(bootcamp)
                .flatMap(valid -> bootcampPersistencePort.existsByName(valid.name())
                        .filter(exists -> !exists)
                        .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_ALREADY_EXISTS)))
                        .flatMap(notExists -> verifyCapabilitiesExist(valid.capabilityIds(), messageId)
                                .flatMap(foundCaps -> persistWithCompensation(valid, foundCaps, messageId))))
                .doOnSuccess(created -> {
                    // HU 8: Registro de reporte de manera asíncrona sin afectar el rendimiento del registro
                    reportGatewayPort.sendBootcampReportAsync(created, messageId)
                            .subscribeOn(Schedulers.boundedElastic())
                            .subscribe(ignored -> {}, error -> {});
                });
    }

    @Override
    public Mono<PageResult<Bootcamp>> listBootcamps(int page, int size, String sortBy,
                                                    String sortDirection, String messageId) {
        String resolvedSortBy = (sortBy == null || sortBy.isBlank()) ? Constants.SORT_BY_NAME : sortBy.trim();
        String resolvedDirection = (sortDirection == null || sortDirection.isBlank())
                ? Constants.SORT_ASC : sortDirection.trim().toLowerCase();

        if (page < 0 || size < 1 || size > Constants.MAX_PAGE_SIZE) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PAGINATION));
        }
        if (!Constants.SORT_BY_NAME.equals(resolvedSortBy)
                && !Constants.SORT_BY_CAPABILITY_COUNT.equals(resolvedSortBy)) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_SORT_FIELD));
        }
        if (!Constants.SORT_ASC.equals(resolvedDirection) && !Constants.SORT_DESC.equals(resolvedDirection)) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_SORT_DIRECTION));
        }

        boolean ascending = Constants.SORT_ASC.equals(resolvedDirection);
        if (Constants.SORT_BY_NAME.equals(resolvedSortBy)) {
            return listSortedByName(page, size, ascending, messageId);
        }
        return listSortedByCapabilityCount(page, size, ascending, messageId);
    }

    @Override
    public Mono<Bootcamp> getBootcampById(Long id, String messageId) {
        if (id == null || id <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PARAMETERS));
        }
        return bootcampPersistencePort.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_NOT_FOUND)))
                .flatMap(bootcamp -> capabilityGatewayPort.getCapabilitiesByBootcampId(id, messageId)
                        .collectList()
                        .map(caps -> new Bootcamp(
                                bootcamp.id(), bootcamp.name(), bootcamp.description(),
                                bootcamp.launchDate(), bootcamp.duration(), null, caps
                        )));
    }

    @Override
    public Flux<Bootcamp> getBootcampsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Flux.empty();
        }
        return bootcampPersistencePort.findAllByIds(ids);
    }

    @Override
    public Mono<Void> deleteBootcamp(Long id, String messageId) {
        if (id == null || id <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PARAMETERS));
        }
        return bootcampPersistencePort.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_NOT_FOUND)))
                .flatMap(existing -> capabilityGatewayPort.deleteCapabilitiesByBootcampId(id, messageId)
                        .then(bootcampPersistencePort.deleteById(id)))
                .doOnSuccess(ignored -> reportGatewayPort.deleteBootcampReportAsync(id, messageId)
                        .subscribeOn(Schedulers.boundedElastic())
                        .subscribe(ignoredResult -> {}, error -> {}));
    }

    private Mono<List<CapabilitySummary>> verifyCapabilitiesExist(List<Long> capabilityIds, String messageId) {
        return capabilityGatewayPort.getCapabilitiesByIds(capabilityIds, messageId)
                .collectList()
                .flatMap(found -> {
                    if (found.size() != capabilityIds.size()) {
                        return Mono.error(new BusinessException(TechnicalMessage.CAPABILITIES_NOT_FOUND));
                    }
                    return Mono.just(found);
                });
    }

    private Mono<Bootcamp> persistWithCompensation(Bootcamp valid, List<CapabilitySummary> foundCaps,
                                                   String messageId) {
        return bootcampPersistencePort.save(valid)
                .flatMap(saved -> capabilityGatewayPort.associateCapabilitiesToBootcamp(
                                saved.id(), valid.capabilityIds(), messageId)
                        .thenReturn(new Bootcamp(saved.id(), saved.name(), saved.description(),
                                saved.launchDate(), saved.duration(), valid.capabilityIds(), foundCaps))
                        .onErrorResume(ex -> bootcampPersistencePort.deleteById(saved.id())
                                .onErrorResume(cleanupEx -> Mono.empty())
                                .then(Mono.error(ex))));
    }

    private Mono<PageResult<Bootcamp>> listSortedByName(int page, int size, boolean ascending, String messageId) {
        return Mono.zip(
                        bootcampPersistencePort.count(),
                        bootcampPersistencePort.findAllPagedOrderByName(page, size, ascending).collectList()
                )
                .flatMap(tuple -> {
                    long totalElements = tuple.getT1();
                    List<Bootcamp> pageBootcamps = tuple.getT2();
                    int totalPages = calculateTotalPages(totalElements, size);

                    if (pageBootcamps.isEmpty()) {
                        return Mono.just(new PageResult<>(Collections.emptyList(), page, size, totalElements, totalPages));
                    }

                    List<Long> ids = pageBootcamps.stream().map(Bootcamp::id).toList();
                    return capabilityGatewayPort.getCapabilitiesByBootcampIds(ids, messageId)
                            .map(capMap -> new PageResult<>(
                                    enrichWithCapabilities(pageBootcamps, capMap),
                                    page, size, totalElements, totalPages
                            ));
                });
    }

    private Mono<PageResult<Bootcamp>> listSortedByCapabilityCount(int page, int size, boolean ascending,
                                                                   String messageId) {
        return bootcampPersistencePort.findAll()
                .collectList()
                .flatMap(all -> {
                    long totalElements = all.size();
                    int totalPages = calculateTotalPages(totalElements, size);

                    if (all.isEmpty()) {
                        return Mono.just(new PageResult<>(Collections.emptyList(), page, size, 0, 0));
                    }

                    List<Long> allIds = all.stream().map(Bootcamp::id).toList();
                    return capabilityGatewayPort.getCapabilitiesByBootcampIds(allIds, messageId)
                            .map(capMap -> {
                                Comparator<Bootcamp> countComparator = Comparator
                                        .comparingInt((Bootcamp b) -> b.capabilities().size());
                                if (!ascending) {
                                    countComparator = countComparator.reversed();
                                }
                                Comparator<Bootcamp> finalComparator = countComparator
                                        .thenComparing(Bootcamp::name, String.CASE_INSENSITIVE_ORDER);

                                List<Bootcamp> sorted = enrichWithCapabilities(all, capMap)
                                        .stream()
                                        .sorted(finalComparator)
                                        .toList();

                                int fromIndex = page * size;
                                List<Bootcamp> slice = fromIndex >= sorted.size()
                                        ? Collections.emptyList()
                                        : sorted.subList(fromIndex, Math.min(fromIndex + size, sorted.size()));

                                return new PageResult<>(slice, page, size, totalElements, totalPages);
                            });
                });
    }

    private List<Bootcamp> enrichWithCapabilities(List<Bootcamp> bootcamps,
                                                  Map<Long, List<CapabilitySummary>> capMap) {
        return bootcamps.stream()
                .map(bootcamp -> new Bootcamp(
                        bootcamp.id(), bootcamp.name(), bootcamp.description(), bootcamp.launchDate(), bootcamp.duration(),
                        null, capMap.getOrDefault(bootcamp.id(), Collections.emptyList())
                ))
                .toList();
    }

    private int calculateTotalPages(long totalElements, int size) {
        return totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
    }

    private Mono<Bootcamp> validateBootcamp(Bootcamp bootcamp) {
        if (bootcamp == null) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST));
        }
        String name = bootcamp.name() == null ? null : bootcamp.name().trim();
        if (name == null || name.isEmpty()) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_NAME_REQUIRED));
        }
        if (name.length() > Constants.MAX_NAME_LENGTH) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_NAME_MAX_LENGTH));
        }
        String description = bootcamp.description() == null ? null : bootcamp.description().trim();
        if (description == null || description.isEmpty()) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DESCRIPTION_REQUIRED));
        }
        if (description.length() > Constants.MAX_DESCRIPTION_LENGTH) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DESCRIPTION_MAX_LENGTH));
        }
        if (bootcamp.launchDate() == null) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_LAUNCH_DATE_REQUIRED));
        }
        if (bootcamp.duration() == null || bootcamp.duration() <= 0) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DURATION_INVALID));
        }
        List<Long> capIds = bootcamp.capabilityIds();
        if (capIds == null || capIds.size() < Constants.MIN_CAPABILITIES) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_MIN_CAPABILITIES));
        }
        if (capIds.size() > Constants.MAX_CAPABILITIES) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_MAX_CAPABILITIES));
        }
        Set<Long> uniqueIds = new HashSet<>(capIds);
        if (uniqueIds.size() != capIds.size() || uniqueIds.contains(null)) {
            return Mono.error(new BusinessException(TechnicalMessage.BOOTCAMP_DUPLICATE_CAPABILITIES));
        }
        return Mono.just(new Bootcamp(null, name, description, bootcamp.launchDate(),
                bootcamp.duration(), List.copyOf(capIds), Collections.emptyList()));
    }
}
