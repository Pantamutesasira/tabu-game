package org.example.tabu.rest.dto;

/** Single JSON shape used for every non-2xx response body across the whole API. */
public class ErrorResponseDTO {

    private String error;

    public ErrorResponseDTO() {
    }

    public ErrorResponseDTO(String error) {
        this.error = error;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
