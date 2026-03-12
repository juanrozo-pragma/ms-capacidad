package com.reto.reactivo.domain.port.out;

import com.reto.reactivo.domain.model.Capacidad;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface CapacidadPersistencePort {
    Mono<Capacidad> save(Capacidad capacidad);
    Flux<Capacidad> findAll(int page, int size, String orderBy, String direction);
    Mono<Long> countTotal();
    Flux<Capacidad> findByIds(Set<Long> ids);

}
