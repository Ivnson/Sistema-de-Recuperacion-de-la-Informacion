package com.ejemplo.controller;

import java.io.IOException;
import java.util.List;

import org.apache.solr.client.solrj.SolrServerException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ejemplo.dto.DocumentoDTO;
import com.ejemplo.service.SolrSearchService;

//API REST: LA PAGINA WEB LLAMA A /api/query?q=texto Y RECIBE LOS RESULTADOS EN JSON
@RestController
@RequestMapping("/api/query")
@CrossOrigin(origins = "*")
public class SolrQueryController {

    private final SolrSearchService servicioBusqueda;

    public SolrQueryController(SolrSearchService servicioBusqueda) {
        this.servicioBusqueda = servicioBusqueda;
    }

    @GetMapping
    public List<DocumentoDTO> buscar(@RequestParam("q") String texto) throws SolrServerException, IOException {
        return servicioBusqueda.buscar(texto);
    }
}
