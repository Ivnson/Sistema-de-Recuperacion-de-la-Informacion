package com.ejemplo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

//LO QUE DEVUELVE OLLAMA. NOS INTERESA "response" (TEXTO GENERADO) Y "error" (SI ALGO FALLA)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RespuestaOllamaDTO {

    private String response;
    private String error;

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
