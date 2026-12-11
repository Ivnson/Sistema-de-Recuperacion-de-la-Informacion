package com.ejemplo.service;

import java.io.IOException;
import java.util.List;

import org.apache.solr.client.solrj.SolrServerException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ejemplo.dto.DocumentoDTO;
import com.ejemplo.dto.RespuestaRagDTO;

//RAG = RECUPERACION (SOLR) + GENERACION (OLLAMA)
@Service
public class RagService {

    private final SolrSearchService servicioSolr;
    private final OllamaService servicioOllama;

    //CUANTOS DOCUMENTOS DE SOLR SE PASAN COMO CONTEXTO
    @Value("${rag.documentos}")
    private int numDocumentos;

    //MODO TEST (MUESTRA CONTEXTO Y PROMPT)
    @Value("${rag.test}")
    private boolean test;

    public RagService(SolrSearchService servicioSolr, OllamaService servicioOllama) {
        this.servicioSolr = servicioSolr;
        this.servicioOllama = servicioOllama;
    }

    public RespuestaRagDTO preguntar(String pregunta) throws SolrServerException, IOException {

        //1. RECUPERACION: LOS DOCUMENTOS MAS RELEVANTES SEGUN SOLR
        List<DocumentoDTO> documentos = servicioSolr.buscar(pregunta, numDocumentos);

        //2. AUMENTO: SE CONSTRUYE EL PROMPT CON LA PREGUNTA Y EL CONTEXTO
        String contexto = construirContexto(documentos);
        String prompt = "Eres un asistente medico. Usa el Contexto (articulos medicos en ingles) "
                + "para responder en español, en un parrafo corto y claro, sin copiar el contexto. "
                + "Indica entre parentesis los documentos que usas, por ejemplo (Documento 675).\n\n"
                + "Contexto:\n" + contexto + "\n"
                + "Pregunta: " + pregunta + "\n"
                + "Respuesta:";

        //3. GENERACION: EL MODELO REDACTA LA RESPUESTA
        String respuesta = servicioOllama.generar(prompt);

        if (test) {
            System.out.println("CONTEXTO:\n" + contexto);
            System.out.println("PROMPT:\n" + prompt);
            System.out.println("RESPUESTA:\n" + respuesta);
            return new RespuestaRagDTO(respuesta, documentos, true, contexto, prompt);
        }
        return new RespuestaRagDTO(respuesta, documentos, false, null, null);
    }

    //JUNTA EL TEXTO DE LOS DOCUMENTOS RECUPERADOS
    private String construirContexto(List<DocumentoDTO> documentos) {

        if (documentos.isEmpty()) {
            return "No se encontraron documentos relevantes en Solr.";
        }

        StringBuilder contexto = new StringBuilder();
        for (int i = 0; i < documentos.size(); i++) {
            DocumentoDTO doc = documentos.get(i);
            contexto.append("Documento ").append(doc.getId()).append(": ")
                    .append(doc.getTitulo()).append(" ")
                    .append(doc.getResumen()).append("\n");
        }
        return contexto.toString();
    }
}
