package com.example.gestorjuegos.modelos;

/**
 * Clase Juego - Modelo de datos (POJO)
 * Representa un videojuego en el inventario con todos sus atributos
 */
public class Juego {

    // Atributos privados de la clase
    private int id;
    private String titulo;
    private String descripcion;
    private String genero;
    private String plataforma;
    private boolean completado;
    private boolean digital;

    /**
     * Constructor vacío
     * Necesario para crear objetos sin parámetros
     */
    public Juego() {
    }

    /**
     * Constructor con todos los parámetros excepto ID
     * El ID se genera automáticamente en la base de datos
     */
    public Juego(String titulo, String descripcion, String genero,
                 String plataforma, boolean completado, boolean digital) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.genero = genero;
        this.plataforma = plataforma;
        this.completado = completado;
        this.digital = digital;
    }

    /**
     * Constructor completo con todos los parámetros
     */
    public Juego(int id, String titulo, String descripcion, String genero,
                 String plataforma, boolean completado, boolean digital) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.genero = genero;
        this.plataforma = plataforma;
        this.completado = completado;
        this.digital = digital;
    }

    // ========== MÉTODOS GETTER ==========

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getGenero() {
        return genero;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public boolean isCompletado() {
        return completado;
    }

    public boolean isDigital() {
        return digital;
    }

    // ========== MÉTODOS SETTER ==========

    public void setId(int id) {
        this.id = id;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public void setCompletado(boolean completado) {
        this.completado = completado;
    }

    public void setDigital(boolean digital) {
        this.digital = digital;
    }

    /**
     * Método toString para representación en texto del objeto
     * Útil para depuración y logs
     */
    @Override
    public String toString() {
        return "Juego{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", genero='" + genero + '\'' +
                ", plataforma='" + plataforma + '\'' +
                ", completado=" + completado +
                ", digital=" + digital +
                '}';
    }
}