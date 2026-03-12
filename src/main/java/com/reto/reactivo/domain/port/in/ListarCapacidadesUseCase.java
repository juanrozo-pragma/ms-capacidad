package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.infrastructure.dto.PagedCapacidadResponse;
import reactor.core.publisher.Mono;

public interface ListarCapacidadesUseCase {
    Mono<PagedCapacidadResponse> ejecutar(int page, int size, String orderBy, String direction);
}
