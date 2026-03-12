package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.domain.model.Capacidad;
import reactor.core.publisher.Flux;

import java.util.Set;

public interface ObtenerCapacidadesPorIdsUseCase {
    Flux<Capacidad> ejecutar(Set<Long> ids);
}
