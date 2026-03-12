package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.CapacidadException;
import com.reto.reactivo.domain.model.Capacidad;
import com.reto.reactivo.domain.model.TecnologiaRef;
import com.reto.reactivo.domain.port.out.CapacidadPersistencePort;
import com.reto.reactivo.domain.port.out.TecnologiaClientPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests para CrearCapacidadService")
class CrearCapacidadServiceTest {

    @Mock
    private CapacidadPersistencePort capacidadRepository;

    @Mock
    private TecnologiaClientPort tecnologiaClient;

    @InjectMocks
    private CrearCapacidadService service;

    private Set<Long> tecnologiaIds;

    @BeforeEach
    void setUp() {
        tecnologiaIds = Set.of(1L, 2L, 3L);
    }

    @Test
    @DisplayName("Éxito: Crear capacidad con exactamente 3 tecnologías válidas")
    void crearCapacidad_exito_conTresTecnologias() {
        // Arrange: Simulamos el retorno del client (solo refs, no la entidad completa)
        List<TecnologiaRef> refsMock = List.of(
                TecnologiaRef.builder().id(1L).nombre("Java").build(),
                TecnologiaRef.builder().id(2L).nombre("Spring").build(),
                TecnologiaRef.builder().id(3L).nombre("React").build()
        );

        when(tecnologiaClient.obtenerTecnologiasPorIds(anySet()))
                .thenReturn(Flux.fromIterable(refsMock));

        Capacidad capacidadGuardada = Capacidad.builder()
                .id(10L)
                .nombre("Desarrollador Full Stack")
                .descripcion("Capacidad principal")
                .tecnologias(new HashSet<>(refsMock))
                .build();

        when(capacidadRepository.save(any(Capacidad.class)))
                .thenReturn(Mono.just(capacidadGuardada));

        // Act & Assert
        StepVerifier.create(service.ejecutar("Desarrollador Full Stack", "Capacidad principal", tecnologiaIds))
                .expectNextMatches(c ->
                        c.getId().equals(10L) &&
                                c.getNombre().equals("Desarrollador Full Stack") &&
                                c.getTecnologias().size() == 3 &&
                                c.getTecnologias().stream().allMatch(r -> r.getNombre() != null))
                .verifyComplete();

        verify(tecnologiaClient).obtenerTecnologiasPorIds(tecnologiaIds);
        verify(capacidadRepository).save(argThat(c ->
                c.getNombre().equals("Desarrollador Full Stack") &&
                        c.getTecnologias().size() == 3));
    }

    @Test
    @DisplayName("Éxito: Crear capacidad con 5 tecnologías válidas")
    void crearCapacidad_exito_conCincoTecnologias() {
        Set<Long> ids = LongStream.rangeClosed(1, 5).boxed().collect(Collectors.toSet());

        List<TecnologiaRef> refs = ids.stream()
                .map(id -> TecnologiaRef.builder().id(id).nombre("Tech " + id).build())
                .toList();

        when(tecnologiaClient.obtenerTecnologiasPorIds(anySet())).thenReturn(Flux.fromIterable(refs));

        when(capacidadRepository.save(any())).thenAnswer(invocation -> {
            Capacidad c = invocation.getArgument(0);
            return Mono.just(c.withId(100L)); // simula guardado con ID
        });

        StepVerifier.create(service.ejecutar("Multi Tech", "Descripción", ids))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    @DisplayName("Error: Menos de 3 tecnologías")
    void crearCapacidad_error_menosDeTresTecnologias() {
        Set<Long> ids = Set.of(1L, 2L);

        StepVerifier.create(service.ejecutar("Nombre", "Desc", ids))
                .expectErrorMatches(throwable ->
                        throwable instanceof CapacidadException &&
                                throwable.getMessage().contains("al menos 3 tecnologías"))
                .verify();

        verifyNoInteractions(tecnologiaClient);
        verifyNoInteractions(capacidadRepository);
    }

    @Test
    @DisplayName("Error: Más de 20 tecnologías")
    void crearCapacidad_error_masDeVeinteTecnologias() {
        Set<Long> ids = LongStream.rangeClosed(1, 21).boxed().collect(Collectors.toSet());

        StepVerifier.create(service.ejecutar("Nombre", "Desc", ids))
                .expectErrorMatches(throwable ->
                        throwable instanceof CapacidadException &&
                                throwable.getMessage().contains("más de 20 tecnologías"))
                .verify();

        verifyNoInteractions(tecnologiaClient);
        verifyNoInteractions(capacidadRepository);
    }

    @Test
    @DisplayName("Error: No todas las tecnologías existen")
    void crearCapacidad_error_tecnologiasNoExisten() {
        List<TecnologiaRef> refsMock = List.of(
                TecnologiaRef.builder().id(1L).nombre("Java").build(),
                TecnologiaRef.builder().id(2L).nombre("Spring").build()
                // solo 2 de 3
        );

        when(tecnologiaClient.obtenerTecnologiasPorIds(anySet()))
                .thenReturn(Flux.fromIterable(refsMock));

        StepVerifier.create(service.ejecutar("Nombre", "Desc", tecnologiaIds))
                .expectErrorMatches(throwable ->
                        throwable instanceof CapacidadException &&
                                throwable.getMessage().contains("Algunas tecnologías enviadas no existen"))
                .verify();

        verify(tecnologiaClient).obtenerTecnologiasPorIds(tecnologiaIds);
        verifyNoInteractions(capacidadRepository);
    }

    @Test
    @DisplayName("Error: El client falla (excepción propagada)")
    void crearCapacidad_error_clientFalla() {
        when(tecnologiaClient.obtenerTecnologiasPorIds(anySet()))
                .thenReturn(Flux.error(new RuntimeException("Servicio de tecnologías caído")));

        StepVerifier.create(service.ejecutar("Nombre", "Desc", tecnologiaIds))
                .expectErrorMatches(t -> t instanceof RuntimeException &&
                        t.getMessage().contains("Servicio de tecnologías caído"))
                .verify();

        verify(tecnologiaClient).obtenerTecnologiasPorIds(tecnologiaIds);
        verifyNoInteractions(capacidadRepository);
    }
}