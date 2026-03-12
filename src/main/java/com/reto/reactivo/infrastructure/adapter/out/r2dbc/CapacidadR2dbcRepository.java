package com.reto.reactivo.infrastructure.adapter.out.r2dbc;

import com.reto.reactivo.domain.model.Capacidad;
import com.reto.reactivo.domain.port.out.CapacidadPersistencePort;
import com.reto.reactivo.domain.port.out.TecnologiaClientPort;
import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class CapacidadR2dbcRepository implements CapacidadPersistencePort {

    private final DatabaseClient databaseClient;
    private final TecnologiaClientPort tecnologiaClient;

    public CapacidadR2dbcRepository(DatabaseClient databaseClient, TecnologiaClientPort tecnologiaClient) {
        this.databaseClient = databaseClient;
        this.tecnologiaClient = tecnologiaClient;
    }

    @Override
    public Mono<Capacidad> save(Capacidad capacidad) {
        return databaseClient.inConnection(connection -> {
            // Paso 1: INSERT en capacidades y obtener el ID generado
            Mono<Long> capacidadIdMono = Mono.from(connection.createStatement(
                        "INSERT INTO capacidades (nombre, descripcion) VALUES (?, ?)"
                    )
                    .bind(0, capacidad.getNombre())
                    .bind(1, capacidad.getDescripcion())
                    .execute())
                    .flatMap(result -> Mono.from(result.getRowsUpdated())
                            .then(Mono.from(connection.createStatement("SELECT LAST_INSERT_ID() AS id").execute()))
                            .flatMap(r -> Mono.from(r.map((row, metadata) -> row.get("id", Long.class)))));

            return capacidadIdMono.flatMap(capacidadId -> {
                // Paso 2: Insertar las relaciones en capacidad_tecnologia (si hay tecnologías)
                Flux<Void> insertRelaciones = Flux.fromIterable(capacidad.getTecnologias())
                        .concatMap(tech -> Mono.from(connection.createStatement(
                                "INSERT INTO capacidad_tecnologia (capacidad_id, tecnologia_id) VALUES (?, ?)"
                            )
                            .bind(0, capacidadId)
                            .bind(1, tech.getId())
                            .execute())
                                .then());

                // Paso 3: Retornar la Capacidad con ID asignado (y tecnologías originales)
                return insertRelaciones.then(Mono.just(capacidad.withId(capacidadId)));
            });
        });
    }

    @Override
    public Flux<Capacidad> findAll(int page, int size, String orderBy, String direction) {
        String orderField = "nombre".equals(orderBy) ? "nombre" : "COUNT(ct.tecnologia_id)";
        String sql = """
                SELECT c.id, c.nombre, c.descripcion, COUNT(ct.tecnologia_id) as tech_count
                FROM capacidades c
                LEFT JOIN capacidad_tecnologia ct ON c.id = ct.capacidad_id
                GROUP BY c.id, c.nombre, c.descripcion
                ORDER BY %s %s
                LIMIT :limit OFFSET :offset
                """.formatted(orderField, direction);

        return databaseClient.sql(sql)
                .bind("limit", size)
                .bind("offset", page * size)
                .map(row -> Capacidad.ofRaw(
                        row.get("id", Long.class),
                        row.get("nombre", String.class),
                        row.get("descripcion", String.class),
                        new HashSet<>())) // tecnologías se agregan después
                .all()
                .flatMap(this::enrichWithTecnologias);
    }

    @Override
    public Mono<Long> countTotal() {
        return databaseClient.sql("""
            SELECT COUNT(*) AS total 
            FROM capacidades
            """)
                .map(row -> row.get("total", Long.class))
                .one()
                .defaultIfEmpty(0L);
    }

    @Override
    public Flux<Capacidad> findByIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return Flux.empty();

        String placeholders = ids.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = """
            SELECT c.id, c.nombre, c.descripcion
            FROM capacidades c
            WHERE c.id IN (%s)
            """.formatted(placeholders);

        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql(sql);
        int index = 0;
        for (Long id : ids) {
            spec = spec.bind(index++, id);
        }

        return spec
                .map((row, metadata) -> Capacidad.ofRaw(
                        row.get("id", Long.class),
                        row.get("nombre", String.class),
                        row.get("descripcion", String.class),
                        new HashSet<>()))
                .all()
                .flatMap(this::enrichWithTecnologias);
    }

    private Capacidad mapRowToCapacidadSummary(Row row) {
        return Capacidad.builder()
                .id(row.get("id", Long.class))
                .nombre(row.get("nombre", String.class))
                .descripcion(row.get("descripcion", String.class))
                .build();
    }

    private Mono<Capacidad> enrichWithTecnologias(Capacidad capacidad) {
        return databaseClient.sql("""
            SELECT tecnologia_id
            FROM capacidad_tecnologia
            WHERE capacidad_id = :capacidadId
            """)
                .bind("capacidadId", capacidad.getId())
                .map(row -> row.get("tecnologia_id", Long.class))
                .all()
                .collect(Collectors.toSet())  // Set<Long> de IDs
                .flatMap(tecnologiaIds -> {
                    if (tecnologiaIds.isEmpty()) {
                        return Mono.just(capacidad);  // sin tecnologías
                    }

                    // Paso 2: Consultar ms-tecnologia para obtener solo id + nombre
                    return tecnologiaClient.obtenerTecnologiasPorIds(tecnologiaIds)
                            .collect(Collectors.toSet())
                            .map(refs -> {
                                capacidad.setTecnologias(refs);
                                return capacidad;
                            });
                });
    }
}
