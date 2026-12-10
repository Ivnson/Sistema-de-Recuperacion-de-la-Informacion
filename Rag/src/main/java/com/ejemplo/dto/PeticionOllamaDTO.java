package com.ejemplo.dto;

//LO QUE SE ENVIA A OLLAMA (SE CONVIERTE A JSON AUTOMATICAMENTE):
//{ "model": "llama3.2:1b", "prompt": "...", "stream": false }
public class PeticionOllamaDTO {

    private String model;
    private String prompt;
    private boolean stream;

    public PeticionOllamaDTO(String model, String prompt) {
        this.model = model;
        this.prompt = prompt;
        //FALSE -> OLLAMA DEVUELVE LA RESPUESTA COMPLETA DE UNA VEZ
        this.stream = false;
    }

    public String getModel() {
        return model;
    }

    public String getPrompt() {
        return prompt;
    }

    public boolean isStream() {
        return stream;
    }
}
