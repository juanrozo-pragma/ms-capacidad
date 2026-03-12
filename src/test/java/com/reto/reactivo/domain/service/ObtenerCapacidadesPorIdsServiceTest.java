package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.model.Capacidad;
import com.reto.reactivo.domain.model.TecnologiaRef;
import com.reto.reactivo.domain.port.out.CapacidadPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests para ObtenerCapacidadesPorIdsService")
class ObtenerCapacidadesPorIdsServiceTest {

    @Mock
    private CapacidadPersistencePort repository;

    @InjectMocks
    private ObtenerCapacidadesPorIdsService service;

    private Capacidad capacidad1;
    private Capacidad capacidad2;
    private Set<Long> ids;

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
        ids = Set.of(1L, 2L);
    }

    @Test
    @DisplayName("IDs nulos o vacíos retorna vacío")
    void idsNulosOVacios() {
        StepVerifier.create(service.ejecutar(null))
                .verifyComplete();
        StepVerifier.create(service.ejecutar(Set.of()))
                .verifyComplete();
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("IDs válidos retorna capacidades")
    void idsValidos() {
        when(repository.findByIds(ids)).thenReturn(Flux.just(capacidad1, capacidad2));
        StepVerifier.create(service.ejecutar(ids))
                .expectNextMatches(c -> c.getId().equals(1L))
                .expectNextMatches(c -> c.getId().equals(2L))
                .verifyComplete();
        verify(repository).findByIds(ids);
    }

    @Test
    @DisplayName("IDs válidos pero no existen capacidades")
    void idsValidosSinResultados() {
        when(repository.findByIds(ids)).thenReturn(Flux.empty());
        StepVerifier.create(service.ejecutar(ids))
                .verifyComplete();
        verify(repository).findByIds(ids);
    }

    @Test
    @DisplayName("Error en el repositorio")
    void errorRepositorio() {
        when(repository.findByIds(ids)).thenReturn(Flux.error(new RuntimeException("DB error")));
        StepVerifier.create(service.ejecutar(ids))
                .expectErrorMatches(t -> t instanceof RuntimeException && t.getMessage().contains("DB error"))
                .verify();
        verify(repository).findByIds(ids);
    }
}