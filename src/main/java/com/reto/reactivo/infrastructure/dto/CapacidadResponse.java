package com.reto.reactivo.infrastructure.dto;

import com.reto.reactivo.domain.model.TecnologiaRef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CapacidadResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private Set<TecnologiaRef> tecnologias;
}
