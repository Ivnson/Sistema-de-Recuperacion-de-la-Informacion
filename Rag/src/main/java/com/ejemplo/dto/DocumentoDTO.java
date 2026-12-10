package com.ejemplo.dto;

//UN RESULTADO DE LA BUSQUEDA TAL Y COMO SE ENVIA A LA PAGINA WEB (EN JSON)
public class DocumentoDTO {

    private String id;
    private String titulo;
    private String resumen;
    private float puntuacion;

    //CONSTRUCTOR VACIO (LO NECESITA SPRING PARA EL JSON)
    public DocumentoDTO() {
    }

    public DocumentoDTO(String id, String titulo, String resumen, float puntuacion) {
        this.id = id;
        this.titulo = titulo;
        this.resumen = resumen;
        this.puntuacion = puntuacion;
    }

    //GETTERS Y SETTERS
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public float getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(float puntuacion) {
        this.puntuacion = puntuacion;
    }
}
