package com.reto.reactivo.infrastructure.adapter.in.web;

import com.reto.reactivo.domain.port.in.CrearCapacidadUseCase;
import com.reto.reactivo.domain.port.in.ListarCapacidadesUseCase;
import com.reto.reactivo.domain.port.in.ObtenerCapacidadesPorIdsUseCase;
import com.reto.reactivo.infrastructure.dto.CapacidadRequest;
import com.reto.reactivo.infrastructure.dto.CapacidadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CapacidadHandler {

    private final CrearCapacidadUseCase crearUseCase;
    private final ListarCapacidadesUseCase listarUseCase;
    private final ObtenerCapacidadesPorIdsUseCase obtenerPorIdsUseCase;

    public Mono<ServerResponse> crearCapacidad(ServerRequest request) {
        return request.bodyToMono(CapacidadRequest.class)
                .flatMap(req -> crearUseCase.ejecutar(
                        req.getNombre(),
                        req.getDescripcion(),
                        req.getTecnologiaIds()
                ))
                .flatMap(capacidad -> ServerResponse
                        .created(URI.create("/capacidades/" + capacidad.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(new CapacidadResponse(
                                capacidad.getId(),
                                capacidad.getNombre(),
                                capacidad.getDescripcion(),
                                capacidad.getTecnologias()
                        )))
                .onErrorResume(IllegalArgumentException.class, e ->
                        ServerResponse.badRequest().bodyValue(e.getMessage()))
                .onErrorResume(Exception.class, e ->
                        ServerResponse.status(500).bodyValue("Error: " + e.getMessage()));
    }

    public Mono<ServerResponse> listarCapacidades(ServerRequest request) {
        int page = Integer.parseInt(request.queryParam("page").orElse("0"));
        int size = Integer.parseInt(request.queryParam("size").orElse("10"));
        String orderBy = request.queryParam("orderBy").orElse("nombre");
        String direction = request.queryParam("direction").orElse("ASC");

        if (page < 0 || size <= 0 || size > 100) {
            return ServerResponse.badRequest().bodyValue("Parámetros de paginación inválidos");
        }

        return listarUseCase.ejecutar(page, size, orderBy, direction)
                .flatMap(pagedResponse -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(pagedResponse));
    }

    public Mono<ServerResponse> listarPorIds(ServerRequest request) {
        String idsParam = request.queryParam("ids").orElse("");
        if (idsParam.isBlank())
            return ServerResponse.badRequest().bodyValue("Parámetro 'ids' requerido");

        Set<Long> ids;
        try {
            ids = Arrays.stream(idsParam.split(","))
                    .map(String::trim)
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());
        } catch (NumberFormatException e) {
            return ServerResponse.badRequest().bodyValue("IDs inválidos: deben ser números separados por coma");
        }

        return obtenerPorIdsUseCase.ejecutar(ids)
                .map(c -> new CapacidadResponse(
                        c.getId(),
                        c.getNombre(),
                        c.getDescripcion(),
                        c.getTecnologias()))
                .collectList()
                .flatMap(list -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(list))
                .onErrorResume(Exception.class, e ->
                        ServerResponse.status(500).bodyValue("Error: " + e.getMessage()));
    }
}
