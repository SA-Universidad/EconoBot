package com.econobot;

import java.io.Serializable;

/**
 * Representa una opción de compra de un producto, con flujos netos anuales,
 * vida útil, tasa de interés y valor de rescate.
 * Permite calcular VAN, TIR y CAUE para comparar entre opciones.
 */
public class OpcionCompra implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idOpcion;
    private String nombreProducto;
    private double precioInicial;
    private double[] flujosNetos;   // Arreglo de flujos anuales (tamaño = vidaUtil)
    private int vidaUtil;           // Años de vida útil
    private double tasaInteres;     // Tasa anual (en porcentaje, ej. 10 para 10%)
    private double valorRescate;    // Valor residual al final de la vida útil

    private static int contadorId = 1;

/**
 * Constructor que recibe todos los datos.
 * @param flujosNetos Arreglo con los flujos netos para cada año (debe ser del mismo tamaño que vidaUtil).
 */
    public OpcionCompra(String nombreProducto, double precioInicial, double[] flujosNetos,
                        int vidaUtil, double tasaInteres, double valorRescate) {
        this.idOpcion = contadorId++;
        this.nombreProducto = nombreProducto;
        this.precioInicial = precioInicial;
        this.flujosNetos = flujosNetos.clone(); // Copia defensiva
        this.vidaUtil = vidaUtil;
        this.tasaInteres = tasaInteres;
        this.valorRescate = valorRescate;
    }

// Getters
    public int getIdOpcion() { return idOpcion; }
    public String getNombreProducto() { return nombreProducto; }
    public double getPrecioInicial() { return precioInicial; }
    public double[] getFlujosNetos() { return flujosNetos.clone(); }
    public int getVidaUtil() { return vidaUtil; }
    public double getTasaInteres() { return tasaInteres; }
    public double getValorRescate() { return valorRescate; }

// Setters (con validaciones básicas)
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public void setPrecioInicial(double precioInicial) { this.precioInicial = precioInicial; }
    public void setFlujosNetos(double[] flujosNetos) { this.flujosNetos = flujosNetos.clone(); }
    public void setVidaUtil(int vidaUtil) { this.vidaUtil = vidaUtil; }
    public void setTasaInteres(double tasaInteres) { this.tasaInteres = tasaInteres; }
    public void setValorRescate(double valorRescate) { this.valorRescate = valorRescate; }

/**
 * Calcula el Valor Actual Neto (VAN) usando la fórmula:
 * VAN = -precioInicial + Σ (flujoNeto_i / (1 + tasa)^i) + valorRescate / (1 + tasa)^vidaUtil
 * @return VAN calculado.
 */
    public double calcularVAN() {
        double tasaDecimal = tasaInteres / 100.0;
        double van = -precioInicial;
        for (int i = 0; i < vidaUtil; i++) {
            van += flujosNetos[i] / Math.pow(1 + tasaDecimal, i + 1);
        }
// Agregar valor de rescate al final
        van += valorRescate / Math.pow(1 + tasaDecimal, vidaUtil);
        return van;
    }

/**
 * Calcula la Tasa Interna de Retorno (TIR) usando el método de Newton-Raphson.
 * Se busca la tasa que hace que el VAN sea 0.
 * @return TIR en porcentaje (ej. 12.5), o -1 si no converge.
 */
    public double calcularTIR() {
        double tasaInicial = 0.1; // 10% como punto de partida
        double tolerancia = 1e-6;
        int maxIteraciones = 1000;

        double tasa = tasaInicial;
        for (int i = 0; i < maxIteraciones; i++) {
            double van = calcularVANConTasa(tasa);
            double derivada = derivadaVAN(tasa);
            if (Math.abs(derivada) < 1e-12) {
                return -1; // Derivada muy pequeña, no converge
            }
            double nuevaTasa = tasa - van / derivada;
            if (Math.abs(nuevaTasa - tasa) < tolerancia) {
                return nuevaTasa * 100; // Convertir a porcentaje
            }
            tasa = nuevaTasa;
        }
        return -1; // No convergió
    }

/**
 * Método auxiliar para calcular el VAN dada una tasa específica (usado en TIR).
 */
    private double calcularVANConTasa(double tasaDecimal) {
        double van = -precioInicial;
        for (int i = 0; i < vidaUtil; i++) {
            van += flujosNetos[i] / Math.pow(1 + tasaDecimal, i + 1);
        }
        van += valorRescate / Math.pow(1 + tasaDecimal, vidaUtil);
        return van;
    }

/**
 * Derivada numérica del VAN respecto a la tasa (para Newton-Raphson).
 */
    private double derivadaVAN(double tasaDecimal) {
        double delta = 1e-6;
        double van1 = calcularVANConTasa(tasaDecimal + delta);
        double van0 = calcularVANConTasa(tasaDecimal);
        return (van1 - van0) / delta;
    }

/**
 * Calcula el Costo Anual Uniforme Equivalente (CAUE) usando la fórmula:
 * CAUE = VAN * (tasa * (1+tasa)^vidaUtil) / ((1+tasa)^vidaUtil - 1)
 * @return CAUE calculado.
 */
    public double calcularCAUE() {
        double van = calcularVAN();
        double tasaDecimal = tasaInteres / 100.0;
        if (tasaDecimal == 0) {
// Si tasa es 0, el CAUE es simplemente VAN / vidaUtil
            return van / vidaUtil;
        }
        double factor = (tasaDecimal * Math.pow(1 + tasaDecimal, vidaUtil)) /
                        (Math.pow(1 + tasaDecimal, vidaUtil) - 1);
        return van * factor;
    }

    @Override
    public String toString() {
        return nombreProducto + " (VAN: " + String.format("%.2f", calcularVAN()) + ")";
    }
}
