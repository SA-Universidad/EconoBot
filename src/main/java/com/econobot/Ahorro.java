package com.econobot;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clase que representa una meta de ahorro con seguimiento de progreso.
 */
public class Ahorro implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idAhorro;
    private String nombreMeta;
    private double montoObjetivo;
    private double montoActual;
    private LocalDate fechaLimite;

    private static int contadorId = 1;

    public Ahorro(String nombreMeta, double montoObjetivo, LocalDate fechaLimite) {
        this.idAhorro = contadorId++;
        this.nombreMeta = nombreMeta;
        this.montoObjetivo = montoObjetivo;
        this.montoActual = 0.0;
        this.fechaLimite = fechaLimite;
    }

// Getters y setters
    public int getIdAhorro() { return idAhorro; }
    public String getNombreMeta() { return nombreMeta; }
    public void setNombreMeta(String nombreMeta) { this.nombreMeta = nombreMeta; }
    public double getMontoObjetivo() { return montoObjetivo; }
    public void setMontoObjetivo(double montoObjetivo) { this.montoObjetivo = montoObjetivo; }
    public double getMontoActual() { return montoActual; }
    public void setMontoActual(double montoActual) { this.montoActual = montoActual; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }

/**
 * Agrega una cantidad al monto actual, sin superar el objetivo.
 * @param cantidad Monto a agregar.
 * @return true si se agregó (no supera el objetivo), false en caso contrario.
 */
    public boolean agregarAlAhorro(double cantidad) {
        if (montoActual + cantidad <= montoObjetivo) {
            montoActual += cantidad;
            return true;
        }
        return false;
    }

/**
 * Calcula el porcentaje de avance respecto al objetivo.
 * @return Porcentaje (0-100).
 */
    public double calcularPorcentajeAvance() {
        if (montoObjetivo == 0) return 0;
        return (montoActual / montoObjetivo) * 100;
    }

    @Override
    public String toString() {
        return nombreMeta + " - " + montoActual + "/" + montoObjetivo + " (" +
               String.format("%.1f", calcularPorcentajeAvance()) + "%)";
    }
}
