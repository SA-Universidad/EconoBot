package com.econobot;

import java.time.LocalDate;

/**
 * Clase que representa un ingreso (entrada de dinero).
 * Hereda de Transaccion y añade el atributo fuente (origen del ingreso).
 */
public class Ingreso extends Transaccion {

    private static final long serialVersionUID = 1L;

    private String fuente; // Ej: "Salario", "Freelance", "Inversión", "Regalo"

/**
 * Constructor que recibe todos los datos, incluyendo la fuente.
 * Asigna automáticamente el tipo "Ingreso".
 */
    public Ingreso(double monto, String categoria, LocalDate fecha, String descripcion, String fuente) {
        super(monto, categoria, fecha, descripcion);
        this.tipo = "Ingreso";
        this.fuente = fuente;
    }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }

/**
 * Implementación del método abstracto getDetalles().
 * Retorna una cadena con toda la información del ingreso.
 */
    @Override
    public String getDetalles() {
        return "Ingreso: " + getDescripcion() + "\n" +
               "Monto: " + getMonto() + "\n" +
               "Categoría: " + getCategoria() + "\n" +
               "Fuente: " + fuente + "\n" +
               "Fecha: " + getFecha();
    }

/**
 * Sobrescribe la descripción corta para incluir la fuente.
 */
    @Override
    public String getDescripcionCorta() {
        return "Ingreso: " + getCategoria() + " - " + getMonto() + " (" + fuente + ")";
    }
}
