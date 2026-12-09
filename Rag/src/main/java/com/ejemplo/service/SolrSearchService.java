package com.ejemplo.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.HttpSolrClient;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ejemplo.dto.DocumentoDTO;

@Service
public class SolrSearchService {


    //qf -> EN QUE CAMPOS SE BUSCA Y CUANTO PESA CADA UNO
    private static final String CAMPOS_BUSQUEDA = "titulo^1.0 resumen^1.0";

    //pf -> PREMIA SI TODAS LAS PALABRAS APARECEN JUNTAS
    private static final String CAMPOS_FRASE = "titulo^2.0 resumen^2.0";
    private static final int DISTANCIA_FRASE = 2;

    //pf2 -> PREMIA PAREJAS DE PALABRAS SEGUIDAS
    private static final String CAMPOS_PAREJAS = "titulo^1.0 resumen^1.0";
    private static final int DISTANCIA_PAREJAS = 1;

    //pf3 -> PREMIA TRIOS DE PALABRAS SEGUIDAS
    private static final String CAMPOS_TRIOS = "titulo^1.0 resumen^1.0";
    private static final int DISTANCIA_TRIOS = 2;

    //tie -> SI UNA PALABRA SALE EN VARIOS CAMPOS, SUMA ESTA FRACCION DEL RESTO
    private static final String TIE = "0.2";

    private final HttpSolrClient clienteSolr;

    //NUMERO DE RESULTADOS (SE LEE DE application.properties)
    @Value("${buscador.resultados}")
    private int numResultados;

    public SolrSearchService(HttpSolrClient clienteSolr) {
        this.clienteSolr = clienteSolr;
    }

    //BUSCA EL TEXTO EN SOLR CON EL NUMERO DE RESULTADOS DE application.properties
    public List<DocumentoDTO> buscar(String textoBusqueda) throws SolrServerException, IOException {
        return buscar(textoBusqueda, numResultados);
    }

    //BUSCA EL TEXTO EN SOLR Y DEVUELVE LOS "numero" PRIMEROS RESULTADOS ORDENADOS POR PUNTUACION
    public List<DocumentoDTO> buscar(String textoBusqueda, int numero) throws SolrServerException, IOException {

        List<DocumentoDTO> resultados = new ArrayList<>();

        String textoLimpio = limpiarTexto(textoBusqueda);
        if (textoLimpio.isEmpty()) {
            return resultados;
        }

        SolrQuery query = crearConsulta(textoLimpio, numero);
        QueryResponse respuesta = clienteSolr.query(query);
        SolrDocumentList documentos = respuesta.getResults();

        for (int i = 0; i < documentos.size(); i++) {
            SolrDocument doc = documentos.get(i);

            String id = campoComoTexto(doc.getFieldValue("id"));
            String titulo = campoComoTexto(doc.getFieldValue("titulo"));
            String resumen = campoComoTexto(doc.getFieldValue("resumen"));
            float puntuacion = (Float) doc.getFieldValue("score");

            resultados.add(new DocumentoDTO(id, titulo, resumen, puntuacion));
        }

        return resultados;
    }

    //MONTA LA CONSULTA edismax CON LOS PARAMETROS DE ARRIBA
    private SolrQuery crearConsulta(String texto, int numero) {

        SolrQuery query = new SolrQuery();
        query.setQuery(texto);
        query.set("defType", "edismax");

        //CADA PALABRA SE ANALIZA POR SEPARADO (SOLO SINONIMOS DE UNA PALABRA)
        query.set("sow", "true");

        //CAMPOS Y PESOS
        query.set("qf", CAMPOS_BUSQUEDA);

        //BONUS POR PROXIMIDAD: FRASE COMPLETA, PAREJAS Y TRIOS
        query.set("pf", CAMPOS_FRASE);
        query.set("ps", DISTANCIA_FRASE);
        query.set("pf2", CAMPOS_PAREJAS);
        query.set("ps2", DISTANCIA_PAREJAS);
        query.set("pf3", CAMPOS_TRIOS);
        query.set("ps3", DISTANCIA_TRIOS);

        //MEZCLA DE CAMPOS
        query.set("tie", TIE);

        //BASTA CON QUE APAREZCA UNA DE LAS PALABRAS PARA QUE EL DOCUMENTO SALGA
        query.set("mm", "1");

        //CAMPOS QUE QUEREMOS DE VUELTA Y CUANTOS RESULTADOS
        query.setFields("id", "titulo", "resumen", "score");
        query.setRows(numero);

        return query;
    }

    //QUITA SIGNOS RAROS Y PASA A MINUSCULAS (ASI "AND", "OR", "NOT" NO SON OPERADORES)
    private String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.replaceAll("[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s]", " ");
        limpio = limpio.replaceAll("\\s+", " ").trim();
        return limpio.toLowerCase();
    }

    //UN CAMPO DE SOLR PUEDE VENIR COMO TEXTO O COMO LISTA (MULTIVALUADO). LO DEVOLVEMOS SIEMPRE COMO TEXTO
    private String campoComoTexto(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof List) {
            List<?> lista = (List<?>) valor;
            StringBuilder resultado = new StringBuilder();
            for (int i = 0; i < lista.size(); i++) {
                if (i > 0) {
                    resultado.append(" ");
                }
                resultado.append(lista.get(i));
            }
            return resultado.toString();
        }
        return valor.toString();
    }
}
