package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.domain.model.Capacidad;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface CrearCapacidadUseCase {
    Mono<Capacidad> ejecutar(String nombre, String descripcion, Set<Long> tecnologiaIds);
}
