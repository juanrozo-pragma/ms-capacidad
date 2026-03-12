package com.reto.reactivo.infrastructure.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PagedCapacidadResponse {
    private List<CapacidadResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
