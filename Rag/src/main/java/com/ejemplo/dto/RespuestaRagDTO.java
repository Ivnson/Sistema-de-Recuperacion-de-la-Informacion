package com.ejemplo.dto;

import java.util.List;

//LO QUE SE ENVIA A LA PAGINA WEB
public class RespuestaRagDTO {

    //TEXTO GENERADO POR EL MODELO
    private String respuesta;

    //DOCUMENTOS DE SOLR USADOS COMO CONTEXTO
    private List<DocumentoDTO> documentos;

    //MODO TEST: SI ES TRUE, SE ENVIAN TAMBIEN EL CONTEXTO Y EL PROMPT
    private boolean test;
    private String contexto;
    private String prompt;

    public RespuestaRagDTO(String respuesta, List<DocumentoDTO> documentos,
                           boolean test, String contexto, String prompt) {
        this.respuesta = respuesta;
        this.documentos = documentos;
        this.test = test;
        this.contexto = contexto;
        this.prompt = prompt;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public List<DocumentoDTO> getDocumentos() {
        return documentos;
    }

    public boolean isTest() {
        return test;
    }

    public String getContexto() {
        return contexto;
    }

    public String getPrompt() {
        return prompt;
    }
}
