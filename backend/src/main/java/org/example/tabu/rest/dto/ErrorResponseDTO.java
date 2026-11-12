package org.example.tabu.rest.dto;

/** Single JSON shape used for every non-2xx response body across the whole API. */
public record ErrorResponseDTO(String error) {
}
