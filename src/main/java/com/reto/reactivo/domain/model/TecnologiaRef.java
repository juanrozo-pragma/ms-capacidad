package com.reto.reactivo.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class TecnologiaRef {
    private Long id;
    private String nombre;
}
