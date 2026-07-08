package com.econobot;


import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clase abstracta que representa una transacción financiera (ingreso o gasto).
 * Contiene los atributos comunes y métodos que serán sobrescritos por las subclases.
 * Implementa Serializable para persistencia.
 */
public abstract class Transaccion implements Serializable {

    private static final long serialVersionUID = 1L;

    protected int idTransaccion;
    protected String tipo;          // "Ingreso" o "Gasto" (se asigna en subclases)
    protected double monto;
    protected String categoria;     // Ej: "Alimentación", "Salario", "Transporte"
    protected LocalDate fecha;
    protected String descripcion;

// Contador estático para generar IDs únicos (no persistente)
    private static int contadorId = 1;

/**
 * Constructor que inicializa los campos comunes.
 * Asigna un ID autoincremental.
 */
    public Transaccion(double monto, String categoria, LocalDate fecha, String descripcion) {
        this.idTransaccion = contadorId++;
        this.monto = monto;
        this.categoria = categoria;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

// Getters y Setters
    public int getIdTransaccion() { return idTransaccion; }
    public String getTipo() { return tipo; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

/**
 * Método abstracto que obliga a las subclases a implementar su propia representación.
 * Se usa para mostrar información detallada.
 */
    public abstract String getDetalles();

/**
 * Método polimórfico: devuelve una descripción corta de la transacción.
 */
    public String getDescripcionCorta() {
        return tipo + ": " + categoria + " - " + monto + " (Fecha: " + fecha + ")";
    }

    @Override
    public String toString() {
        return getDescripcionCorta();
    }
}