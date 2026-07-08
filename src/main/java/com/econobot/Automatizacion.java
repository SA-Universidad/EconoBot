package com.econobot;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clase que representa una regla de automatización (recomendación o alerta).
 * No se utiliza en el Avance 2; Sin embargo, se deja definida para futuras extensiones.
 */

public class Automatizacion implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idRegla;
    private String tipoRegla;      // "Ahorro", "Gasto", "Compra"
    private double monto;
    private int periodicidad;      // Días entre ejecuciones
    private LocalDate fechaProxima;
    private String accionAutomatica; // Descripción de la acción

    private static int contadorId = 1;

    public Automatizacion(String tipoRegla, double monto, int periodicidad,
                          LocalDate fechaProxima, String accionAutomatica) {
        this.idRegla = contadorId++;
        this.tipoRegla = tipoRegla;
        this.monto = monto;
        this.periodicidad = periodicidad;
        this.fechaProxima = fechaProxima;
        this.accionAutomatica = accionAutomatica;
    }

    // Getters y setters (omitidos por brevedad, pero se generan en el código completo)

    public void evaluarReglas(Usuario usuario) {
        // Lógica de evaluación (no implementada en este avance)
    }

    public void ejecutarAccion() {
        // Ejecutar acción (no implementada en este avance)
    }
}
