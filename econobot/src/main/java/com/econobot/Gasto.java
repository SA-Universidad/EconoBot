package com.econobot;

import java.time.LocalDate;

/**
 * Clase que representa un gasto (salida de dinero).
 * Hereda de Transaccion y añade el atributo tipoGasto (fijo, variable o innecesario).
 */
public class Gasto extends Transaccion {

    private static final long serialVersionUID = 1L;

    private String tipoGasto; // "Fijo", "Variable", "Innecesario"

/**
 * Constructor que recibe todos los datos, incluyendo el tipo de gasto.
 * Asigna automáticamente el tipo "Gasto".
 */
    public Gasto(double monto, String categoria, LocalDate fecha, String descripcion, String tipoGasto) {
        super(monto, categoria, fecha, descripcion);
        this.tipo = "Gasto";
        this.tipoGasto = tipoGasto;
    }

    public String getTipoGasto() { return tipoGasto; }
    public void setTipoGasto(String tipoGasto) { this.tipoGasto = tipoGasto; }

/**
 * Implementación del método abstracto getDetalles().
 */
    @Override
    public String getDetalles() {
        return "Gasto: " + getDescripcion() + "\n" +
               "Monto: " + getMonto() + "\n" +
               "Categoría: " + getCategoria() + "\n" +
               "Tipo de gasto: " + tipoGasto + "\n" +
               "Fecha: " + getFecha();
    }

/**
 * Sobrescribe la descripción corta para incluir el tipo de gasto.
 */
    @Override
    public String getDescripcionCorta() {
        return "Gasto: " + getCategoria() + " - " + getMonto() + " (" + tipoGasto + ")";
    }
}
