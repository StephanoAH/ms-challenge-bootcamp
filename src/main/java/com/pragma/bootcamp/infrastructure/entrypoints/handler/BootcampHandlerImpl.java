package com.pragma.bootcamp.infrastructure.entrypoints.handler;

import com.pragma.bootcamp.domain.api.BootcampServicePort;
import com.pragma.bootcamp.domain.enums.TechnicalMessage;
import com.pragma.bootcamp.domain.exceptions.BusinessException;
import com.pragma.bootcamp.domain.exceptions.TechnicalException;
import com.pragma.bootcamp.infrastructure.entrypoints.dto.BootcampRequestDTO;
import com.pragma.bootcamp.infrastructure.entrypoints.mapper.BootcampMapper;
import com.pragma.bootcamp.infrastructure.entrypoints.util.APIResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class BootcampHandlerImpl {

    public static final String X_MESSAGE_ID = "X-Message-Id";

    private final BootcampServicePort servicePort;
    private final BootcampMapper mapper;

    public Mono<ServerResponse> registerBootcamp(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return request.bodyToMono(BootcampRequestDTO.class)
                .switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.INVALID_REQUEST)))
                .flatMap(dto -> servicePort.registerBootcamp(mapper.toDomain(dto), messageId))
                .map(mapper::toResponseDTO)
                .flatMap(saved -> buildSuccess(HttpStatus.CREATED, messageId, TechnicalMessage.BOOTCAMP_CREATED, saved))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> listBootcamps(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return Mono.zip(
                        parseIntQueryParam(request, "page", 0),
                        parseIntQueryParam(request, "size", 10)
                )
                .flatMap(tuple -> {
                    String sortBy = request.queryParam("sortBy").orElse("name");
                    String sortDirection = request.queryParam("sortDirection").orElse("asc");
                    return servicePort.listBootcamps(tuple.getT1(), tuple.getT2(), sortBy, sortDirection, messageId);
                })
                .map(mapper::toPageResponseDTO)
                .flatMap(page -> buildSuccess(HttpStatus.OK, messageId, TechnicalMessage.BOOTCAMPS_FOUND, page))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> getBootcampById(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parsePathLong(request, "id")
                .flatMap(id -> servicePort.getBootcampById(id, messageId))
                .map(mapper::toResponseDTO)
                .flatMap(dto -> buildSuccess(HttpStatus.OK, messageId, TechnicalMessage.BOOTCAMP_FOUND, dto))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> getBootcampsByIds(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parseIdListParam(request, "ids")
                .flatMapMany(servicePort::getBootcampsByIds)
                .map(mapper::toResponseDTO)
                .collectList()
                .flatMap(list -> buildSuccess(HttpStatus.OK, messageId, TechnicalMessage.BOOTCAMPS_FOUND, list))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    public Mono<ServerResponse> deleteBootcamp(ServerRequest request) {
        String messageId = resolveMessageId(request);
        return parsePathLong(request, "id")
                .flatMap(id -> servicePort.deleteBootcamp(id, messageId))
                .then(Mono.defer(() -> buildSuccess(HttpStatus.OK, messageId, TechnicalMessage.BOOTCAMP_DELETED, null)))
                .contextWrite(Context.of(X_MESSAGE_ID, messageId))
                .transform(mono -> handleErrors(mono, messageId));
    }

    private Mono<Long> parsePathLong(ServerRequest request, String name) {
        try {
            return Mono.just(Long.parseLong(request.pathVariable(name)));
        } catch (NumberFormatException ex) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PARAMETERS));
        }
    }

    private Mono<Integer> parseIntQueryParam(ServerRequest request, String paramName, int defaultValue) {
        return request.queryParam(paramName)
                .map(raw -> {
                    try {
                        return Mono.just(Integer.parseInt(raw.trim()));
                    } catch (NumberFormatException ex) {
                        return Mono.<Integer>error(new BusinessException(TechnicalMessage.INVALID_PAGINATION));
                    }
                })
                .orElseGet(() -> Mono.just(defaultValue));
    }

    private Mono<List<Long>> parseIdListParam(ServerRequest request, String paramName) {
        List<String> rawValues = request.queryParams().get(paramName);
        if (rawValues == null || rawValues.isEmpty()) {
            return Mono.just(Collections.emptyList());
        }
        try {
            List<Long> ids = rawValues.stream()
                    .flatMap(rawValue -> Arrays.stream(rawValue.split(",")))
                    .map(String::trim)
                    .filter(token -> !token.isEmpty())
                    .map(Long::parseLong)
                    .toList();
            return Mono.just(ids);
        } catch (NumberFormatException ex) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_PARAMETERS));
        }
    }

    private Mono<ServerResponse> handleErrors(Mono<ServerResponse> mono, String messageId) {
        return mono
                .doOnError(ex -> log.error("Error procesando solicitud de bootcamps messageId={}", messageId, ex))
                .onErrorResume(ServerWebInputException.class, ex -> buildError(HttpStatus.BAD_REQUEST, messageId, TechnicalMessage.INVALID_REQUEST))
                .onErrorResume(BusinessException.class, ex -> {
                    HttpStatus status = switch (ex.getTechnicalMessage()) {
                        case BOOTCAMP_ALREADY_EXISTS -> HttpStatus.CONFLICT;
                        case BOOTCAMP_NOT_FOUND, CAPABILITIES_NOT_FOUND -> HttpStatus.NOT_FOUND;
                        default -> HttpStatus.BAD_REQUEST;
                    };
                    return buildError(status, messageId, ex.getTechnicalMessage());
                })
                .onErrorResume(TechnicalException.class, ex -> buildError(HttpStatus.INTERNAL_SERVER_ERROR, messageId, TechnicalMessage.INTERNAL_ERROR))
                .onErrorResume(ex -> buildError(HttpStatus.INTERNAL_SERVER_ERROR, messageId, TechnicalMessage.INTERNAL_ERROR));
    }

    private <T> Mono<ServerResponse> buildSuccess(HttpStatus status, String identifier, TechnicalMessage msg, T data) {
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(APIResponse.<T>builder()
                        .code(msg.getCode())
                        .message(msg.getMessage())
                        .identifier(identifier)
                        .date(Instant.now().toString())
                        .data(data)
                        .build());
    }

    private Mono<ServerResponse> buildError(HttpStatus status, String identifier, TechnicalMessage msg) {
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(APIResponse.<Void>builder()
                        .code(msg.getCode())
                        .message(msg.getMessage())
                        .identifier(identifier)
                        .date(Instant.now().toString())
                        .errors(List.of(APIResponse.ErrorDTO.builder()
                                .code(msg.getCode())
                                .param(msg.getParam())
                                .message(msg.getMessage())
                                .build()))
                        .build());
    }

    private String resolveMessageId(ServerRequest request) {
        String header = request.headers().firstHeader(X_MESSAGE_ID);
        return (header != null && !header.isBlank()) ? header : UUID.randomUUID().toString();
    }
}
