package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.model.Capacidad;
import com.reto.reactivo.domain.port.in.ListarCapacidadesUseCase;
import com.reto.reactivo.domain.port.out.CapacidadPersistencePort;
import com.reto.reactivo.infrastructure.dto.CapacidadResponse;
import com.reto.reactivo.infrastructure.dto.PagedCapacidadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListarCapacidadesService implements ListarCapacidadesUseCase {

    private final CapacidadPersistencePort repository;

    @Override
    public Mono<PagedCapacidadResponse> ejecutar(int page, int size, String orderBy, String direction) {
        return repository.findAll(page, size, orderBy, direction.toUpperCase())
                .collectList()
                .zipWith(repository.countTotal())
                .map(tuple -> {
                    List<Capacidad> capacidades = tuple.getT1();
                    long total = tuple.getT2();

                    List<CapacidadResponse> content = capacidades.stream()
                            .map(c -> new CapacidadResponse(
                                    c.getId(),
                                    c.getNombre(),
                                    c.getDescripcion(),
                                    c.getTecnologias()
                            ))
                            .toList();

                    return PagedCapacidadResponse.builder()
                            .content(content)
                            .page(page)
                            .size(size)
                            .totalElements(total)
                            .totalPages((int) Math.ceil((double) total / size))
                            .build();
                });
    }
}
