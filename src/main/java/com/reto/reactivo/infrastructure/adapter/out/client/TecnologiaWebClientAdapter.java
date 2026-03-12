package com.reto.reactivo.infrastructure.adapter.out.client;

import com.reto.reactivo.domain.model.TecnologiaRef;
import com.reto.reactivo.domain.port.out.TecnologiaClientPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TecnologiaWebClientAdapter implements TecnologiaClientPort {

    private final WebClient webClient;

    private static final String TECNOLOGIAS_URL = "/tecnologias";

    @Override
    public Flux<TecnologiaRef> obtenerTecnologiasPorIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Flux.empty();
        }

        String idsParam = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        return webClient.get()
                .uri(TECNOLOGIAS_URL + "?ids=" + idsParam)
                .retrieve()
                .bodyToFlux(TecnologiaRef.class)
                .onErrorMap(e -> new RuntimeException("Error al consultar tecnologías: " + e.getMessage()));
    }

    @Override
    public Mono<TecnologiaRef> obtenerTecnologiaPorId(Long id) {
        return webClient.get()
                .uri(TECNOLOGIAS_URL + "/{id}", id)
                .retrieve()
                .bodyToMono(TecnologiaRef.class)
                .onErrorMap(e -> new RuntimeException("Tecnología no encontrada o error: " + e.getMessage()));
    }
}
