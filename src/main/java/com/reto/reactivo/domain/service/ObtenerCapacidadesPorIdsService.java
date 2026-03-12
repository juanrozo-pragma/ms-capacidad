package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.model.Capacidad;
import com.reto.reactivo.domain.port.in.ObtenerCapacidadesPorIdsUseCase;
import com.reto.reactivo.domain.port.out.CapacidadPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class ObtenerCapacidadesPorIdsService implements ObtenerCapacidadesPorIdsUseCase {

    private final CapacidadPersistencePort repository;

    @Override
    public Flux<Capacidad> ejecutar(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return Flux.empty();
        return repository.findByIds(ids);
    }
}
