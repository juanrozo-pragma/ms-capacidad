package com.reto.reactivo.domain.model;

import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
public class Capacidad {

    private Long id;
    private String nombre;
    private String descripcion;
    @Builder.Default
    private Set<TecnologiaRef> tecnologias = new HashSet<>();

    public Capacidad(Long id, String nombre, String descripcion, Set<TecnologiaRef> tecnologias) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la capacidad es obligatorio");
        }
        this.id = id;
        this.nombre = nombre.trim();
        this.descripcion = descripcion != null ? descripcion.trim() : null;
        this.tecnologias = tecnologias != null ? new HashSet<>(tecnologias) : new HashSet<>();

        validarCantidadTecnologias();
    }

    // Constructor privado para uso interno (persistencia), sin validación
    private Capacidad(Long id, String nombre, String descripcion, Set<TecnologiaRef> tecnologias, boolean skipValidation) {
        this.id = id;
        this.nombre = nombre != null ? nombre.trim() : null;
        this.descripcion = descripcion != null ? descripcion.trim() : null;
        this.tecnologias = tecnologias != null ? new HashSet<>(tecnologias) : new HashSet<>();
        // No se valida cantidad de tecnologías
    }

    // Factory para uso en persistencia
    public static Capacidad ofRaw(Long id, String nombre, String descripcion, Set<TecnologiaRef> tecnologias) {
        return new Capacidad(id, nombre, descripcion, tecnologias, true);
    }

    private void validarCantidadTecnologias() {
        if (tecnologias.size() < 3) {
            throw new IllegalArgumentException("Una capacidad debe tener al menos 3 tecnologías asociadas");
        }
        if (tecnologias.size() > 20) {
            throw new IllegalArgumentException("Una capacidad no puede tener más de 20 tecnologías");
        }
    }

    public Capacidad withId(Long newId) {
        return new Capacidad(newId, nombre, descripcion, tecnologias);
    }
}
