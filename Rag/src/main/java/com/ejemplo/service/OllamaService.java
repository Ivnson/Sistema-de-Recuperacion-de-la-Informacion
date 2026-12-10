package com.ejemplo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ejemplo.dto.PeticionOllamaDTO;
import com.ejemplo.dto.RespuestaOllamaDTO;

//LLAMA A LA API DE OLLAMA PARA QUE EL MODELO DE LENGUAJE GENERE EL TEXTO
@Service
public class OllamaService {

    @Value("${ollama.url}")
    private String urlOllama;

    @Value("${ollama.modelo}")
    private String modelo;

    //CLIENTE HTTP DE SPRING
    private final RestTemplate clienteHttp = new RestTemplate();

    //ENVIA EL PROMPT A OLLAMA Y DEVUELVE EL TEXTO GENERADO
    public String generar(String prompt) {

        PeticionOllamaDTO peticion = new PeticionOllamaDTO(modelo, prompt);

        try {
            //POST A http://localhost:11434/api/generate CON LA PETICION EN JSON
            RespuestaOllamaDTO respuesta = clienteHttp.postForObject(urlOllama, peticion, RespuestaOllamaDTO.class);

            if (respuesta == null) {
                return "Error de Ollama: no ha devuelto ninguna respuesta.";
            }
            if (respuesta.getResponse() == null) {
                return "Error de Ollama: " + respuesta.getError();
            }
            return respuesta.getResponse().trim();

        } catch (Exception e) {
            //OLLAMA NO ESTA ARRANCADO O EL MODELO NO ESTA DESCARGADO
            return "Error al conectar con Ollama: " + e.getMessage();
        }
    }
}
