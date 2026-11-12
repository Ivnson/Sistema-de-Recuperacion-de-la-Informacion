package INDEXACIÓN;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.HttpSolrClient;
import org.apache.solr.client.solrj.request.QueryingApi.QueryResponse;
import org.apache.solr.common.SolrDocumentList;

public class CONSULTA {

	// NUMERO DE PALABRAS DE LA CONSULTA (LO FIJA EL ENUNCIADO)
	private static final int NUM_PALABRAS = 5;

	// DOCUMENTOS DEVUELTOS POR CONSULTA (trec_eval MIDE HASTA 1000)
	private static final int NUM_RESULTADOS = 1000;

	// qf -> EN QUE CAMPOS SE BUSCA Y CUANTO PESA CADA UNO
	private static final String CAMPOS_BUSQUEDA = "titulo^1.0 resumen^1.0";

	// pf -> PREMIA SI LAS 5 PALABRAS APARECEN JUNTAS
	private static final String CAMPOS_FRASE = "titulo^2.0 resumen^2.0";
	private static final int DISTANCIA_FRASE = 2;

	// pf2 -> PREMIA PAREJAS DE PALABRAS SEGUIDAS DE LA CONSULTA
	private static final String CAMPOS_PAREJAS = "titulo^1.0 resumen^1.0";
	private static final int DISTANCIA_PAREJAS = 1;

	// pf3 -> PREMIA TRIOS DE PALABRAS SEGUIDAS DE LA CONSULTA
	private static final String CAMPOS_TRIOS = "titulo^1.0 resumen^1.0";
	private static final int DISTANCIA_TRIOS = 2;

	// tie -> SI UNA PALABRA SALE EN VARIOS CAMPOS, SUMA ESTA FRACCION DEL RESTO
	// (0 = SOLO CUENTA EL MEJOR CAMPO, 1 = SE SUMAN TODOS)
	private static final String TIE = "0.2";

	public static void main(String[] args) throws SolrServerException, IOException {

		HttpSolrClient consulta = new HttpSolrClient.Builder("http://localhost:8983/solr/pruebas").build();

		String ficheroSalida = "C:\\Users\\ivan\\Desktop\\apache solar\\RESULTADO.trec";

		try (BufferedWriter escribir = new BufferedWriter(new FileWriter(ficheroSalida))) {
			leerFicheroMedQry(consulta, escribir);
		} catch (Exception e) {
			e.printStackTrace();
		}

		consulta.close();
	}

	private static void leerFicheroMedQry(HttpSolrClient consulta, BufferedWriter escribir) {
		String fileName = "C:\\Users\\ivan\\Desktop\\apache solar\\MED.QRY";

		String idActual = null;
		Boolean leyendoTexto = false;
		StringBuilder texto = new StringBuilder();
		String palabras = null;

		Scanner scan;

		try {
			scan = new Scanner(new File(fileName));

			while (scan.hasNextLine()) {
				String line = scan.nextLine();

				if (line.startsWith(".I") == true) {
					if (idActual != null) {

						// CREAR LA QUERY EN UN METODO
						palabras = obtener5PrimerasPalabras(texto.toString().trim());

						hacerConsulta(consulta, palabras, escribir, idActual);
					}

					leyendoTexto = false;
					texto.setLength(0);
					idActual = line.substring(2).trim();
					System.out.println(idActual);
				} else if (line.startsWith(".W") == true) {
					leyendoTexto = true;
				} else if (leyendoTexto == true) {
					// texto.append(line) ;
					// texto.append("\n") ;
					texto.append(line.trim()).append(" ");

				}
			}
			if (idActual != null) {
				palabras = obtener5PrimerasPalabras(texto.toString().trim());
				hacerConsulta(consulta, palabras, escribir, idActual);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static String obtener5PrimerasPalabras(String texto) {
		String textoLimpio = texto.replaceAll("[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s]", " ").trim();
		String[] palabras = textoLimpio.split("\\s+", 6);

		int numRealdePalabras = Math.min(palabras.length, 5);

		StringBuilder resultado = new StringBuilder();
		for (int i = 0; i < numRealdePalabras; i++) {
			resultado.append(palabras[i]);
			resultado.append(" ");
		}

		System.out.println(resultado.toString().trim());

		return resultado.toString().trim();
	}

	private static void hacerConsulta(HttpSolrClient consulta, String palabras, BufferedWriter escribir,String idActual) {
		SolrQuery query = new SolrQuery();

		query.setQuery(palabras);
		query.set("defType", "edismax");

		//CADA PALABRA SE ANALIZA POR SEPARADO (SOLO SINONIMOS DE UNA PALABRA)
		//LA CONSULTA SE DIVIDE EN PALABRAS DE MODO QUE SOLO SE APLICAN 
		//LOS SINONIMOS DE UNA PALABRA NO DE LA CONSULTA ENTERA
		query.set("sow", "true");
		
		// CAMPOS Y PESOS
		query.set("qf", CAMPOS_BUSQUEDA);

		// BONUS POR PROXIMIDAD: FRASE COMPLETA, PAREJAS Y TRIOS
		query.set("pf", CAMPOS_FRASE);
		query.set("ps", DISTANCIA_FRASE);
		query.set("pf2", CAMPOS_PAREJAS);
		query.set("ps2", DISTANCIA_PAREJAS);
		query.set("pf3", CAMPOS_TRIOS);
		query.set("ps3", DISTANCIA_TRIOS);

		// MEZCLA DE CAMPOS
		query.set("tie", TIE);

		// BASTA CON QUE APAREZCA UNA DE LAS PALABRAS PARA QUE EL DOCUMENTO SALGA
		query.set("mm", "1");
		query.setFields("id", "score");
		query.setRows(1000);

		org.apache.solr.client.solrj.response.QueryResponse rsp = null;
		try {
			rsp = consulta.query(query);
			SolrDocumentList docs = rsp.getResults();

			for (int i = 0; i < docs.size(); i++) {
				String idDoc = (String) docs.get(i).getFieldValue("id");
				Float score = (Float) docs.get(i).getFieldValue("score");

				escribir.write(idActual + " Q0 " + idDoc + " " + (i + 1) + " " + score + " USUARIO->IVAN\n");
			}
		} catch (SolrServerException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
