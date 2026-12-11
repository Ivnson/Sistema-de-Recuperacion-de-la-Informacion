package com.ejemplo.controller;

import java.io.IOException;

import org.apache.solr.client.solrj.SolrServerException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ejemplo.dto.RespuestaRagDTO;
import com.ejemplo.service.RagService;

//API REST DEL RAG: LA PAGINA WEB LLAMA A /api/rag?q=pregunta Y RECIBE LA RESPUESTA GENERADA EN JSON
@RestController
@RequestMapping("/api/rag")
@CrossOrigin(origins = "*")
public class RagController {

    private final RagService servicioRag;

    public RagController(RagService servicioRag) {
        this.servicioRag = servicioRag;
    }

    @GetMapping
    public RespuestaRagDTO preguntar(@RequestParam("q") String pregunta) throws SolrServerException, IOException {
        return servicioRag.preguntar(pregunta);
    }
}
