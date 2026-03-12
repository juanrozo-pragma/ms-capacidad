package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.CapacidadException;
import com.reto.reactivo.domain.model.Capacidad;
import com.reto.reactivo.domain.model.TecnologiaRef;
import com.reto.reactivo.domain.port.in.CrearCapacidadUseCase;
import com.reto.reactivo.domain.port.out.CapacidadPersistencePort;
import com.reto.reactivo.domain.port.out.TecnologiaClientPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrearCapacidadService implements CrearCapacidadUseCase {

    private final CapacidadPersistencePort capacidadRepository;
    private final TecnologiaClientPort tecnologiaClient;

    @Override
    public Mono<Capacidad> ejecutar(String nombre, String descripcion, Set<Long> tecnologiaIds) {
        if (tecnologiaIds == null || tecnologiaIds.size() < 3) {
            return Mono.error(new CapacidadException("Debe asociar al menos 3 tecnologías"));
        }
        if (tecnologiaIds.size() > 20) {
            return Mono.error(new CapacidadException("No se pueden asociar más de 20 tecnologías"));
        }

        // Verificar que no haya duplicados (aunque Set lo maneja, por seguridad)
        if (tecnologiaIds.size() != new HashSet<>(tecnologiaIds).size()) {
            return Mono.error(new CapacidadException("No se permiten tecnologías duplicadas"));
        }

        // Obtener las tecnologías reales desde ms-tecnologia
        return tecnologiaClient.obtenerTecnologiasPorIds(tecnologiaIds)
                .collectList()
                .flatMap(tecnologiasEncontradas -> {
                    if (tecnologiasEncontradas.size() != tecnologiaIds.size()) {
                        return Mono.error(new CapacidadException("Algunas tecnologías enviadas no existen"));
                    }

                    Set<TecnologiaRef> refs = tecnologiasEncontradas.stream()
                            .map(t -> TecnologiaRef.builder()
                                    .id(t.getId())
                                    .nombre(t.getNombre())
                                    .build())
                            .collect(Collectors.toSet());

                    Capacidad nuevaCapacidad = Capacidad.builder()
                            .nombre(nombre)
                            .descripcion(descripcion)
                            .tecnologias(refs)
                            .build();

                    return capacidadRepository.save(nuevaCapacidad);
                });
    }
}
