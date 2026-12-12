## Requisitos previos

Para ejecutar el RAG hace falta tener instalado en el equipo:

1. **Java 17 o superior.**
2. **Apache Solr** con el core `pruebas` indexado con la colección MED
   (indexación y diccionarios en la rama `master`, carpeta `PRACTICA_MB`).
3. **Ollama**, que ejecuta el modelo de lenguaje en local:
   - Descargar e instalar desde https://ollama.com (Windows, macOS o Linux).
   - Descargar el modelo una sola vez desde una terminal:
     ```
     ollama pull llama3.2:1b
     ```
   - Ollama queda funcionando en segundo plano en `http://localhost:11434`.
     No hace falta Docker.

Si Ollama no está arrancado, la búsqueda funciona igual, pero en lugar de la
respuesta generada aparece el mensaje "Error al conectar con Ollama".
