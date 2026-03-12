package com.reto.reactivo.domain.port.out;

import com.reto.reactivo.domain.model.TecnologiaRef;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface TecnologiaClientPort {
    Flux<TecnologiaRef> obtenerTecnologiasPorIds(Set<Long> ids);
    Mono<TecnologiaRef> obtenerTecnologiaPorId(Long id);
}
