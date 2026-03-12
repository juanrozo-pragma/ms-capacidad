package com.reto.reactivo.infrastructure.dto;

import lombok.Data;

import java.util.Set;

@Data
public class CapacidadRequest {
    private String nombre;
    private String descripcion;
    private Set<Long> tecnologiaIds;
}
