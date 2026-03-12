package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.model.Capacidad;
import com.reto.reactivo.domain.model.TecnologiaRef;
import com.reto.reactivo.domain.port.out.CapacidadPersistencePort;
import com.reto.reactivo.infrastructure.dto.CapacidadResponse;
import com.reto.reactivo.infrastructure.dto.PagedCapacidadResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests para ListarCapacidadesService")
class ListarCapacidadesServiceTest {

    @Mock
    private CapacidadPersistencePort repository;

    @InjectMocks
    private ListarCapacidadesService service;

    private Capacidad capacidad1;
    private Capacidad capacidad2;

    @BeforeEach
    void setUp() {
        Set<TecnologiaRef> tecnologias = new HashSet<>(List.of(
                TecnologiaRef.builder().id(1L).nombre("Java").build(),
                TecnologiaRef.builder().id(2L).nombre("Spring").build(),
                TecnologiaRef.builder().id(3L).nombre("React").build()
        ));
        capacidad1 = Capacidad.builder()
                .id(1L)
                .nombre("Backend")
                .descripcion("Desarrollo backend")
                .tecnologias(tecnologias)
                .build();
        capacidad2 = Capacidad.builder()
                .id(2L)
                .nombre("Frontend")
                .descripcion("Desarrollo frontend")
                .tecnologias(tecnologias)
                .build();
    }

    @Test
    @DisplayName("Éxito: Listar capacidades devuelve resultados")
    void listarCapacidades_exito() {
        when(repository.findAll(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(Flux.just(capacidad1, capacidad2));
        when(repository.countTotal()).thenReturn(Mono.just(2L));

        StepVerifier.create(service.ejecutar(0, 10, "nombre", "asc"))
                .assertNext(response -> {
                    // Verifica datos de la página
                    assert response.getPage() == 0;
                    assert response.getSize() == 10;
                    assert response.getTotalElements() == 2L;
                    assert response.getContent().size() == 2;
                    CapacidadResponse c1 = response.getContent().get(0);
                    CapacidadResponse c2 = response.getContent().get(1);
                    assert c1.getId().equals(capacidad1.getId());
                    assert c1.getNombre().equals(capacidad1.getNombre());
                    assert c1.getDescripcion().equals(capacidad1.getDescripcion());
                    assert c1.getTecnologias().equals(capacidad1.getTecnologias());
                    assert c2.getId().equals(capacidad2.getId());
                    assert c2.getNombre().equals(capacidad2.getNombre());
                    assert c2.getDescripcion().equals(capacidad2.getDescripcion());
                    assert c2.getTecnologias().equals(capacidad2.getTecnologias());
                })
                .verifyComplete();

        verify(repository).findAll(0, 10, "nombre", "ASC");
        verify(repository).countTotal();
    }

    @Test
    @DisplayName("Éxito: Listar capacidades vacío")
    void listarCapacidades_vacio() {
        when(repository.findAll(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(Flux.empty());
        when(repository.countTotal()).thenReturn(Mono.just(0L));

        StepVerifier.create(service.ejecutar(0, 10, "nombre", "desc"))
                .assertNext(response -> {
                    assert response.getPage() == 0;
                    assert response.getSize() == 10;
                    assert response.getTotalElements() == 0L;
                    assert response.getContent().isEmpty();
                })
                .verifyComplete();

        verify(repository).findAll(0, 10, "nombre", "DESC");
        verify(repository).countTotal();
    }

    @Test
    @DisplayName("Error: El repositorio falla")
    void listarCapacidades_error() {
        when(repository.findAll(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(Flux.error(new RuntimeException("DB error")));
        when(repository.countTotal()).thenReturn(Mono.just(0L));

        StepVerifier.create(service.ejecutar(0, 10, "nombre", "asc"))
                .expectErrorMatches(t -> t instanceof RuntimeException && t.getMessage().contains("DB error"))
                .verify();

        verify(repository).findAll(0, 10, "nombre", "ASC");
    }
}