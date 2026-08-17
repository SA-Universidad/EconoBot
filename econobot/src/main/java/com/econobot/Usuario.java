package com.econobot;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase Usuario que representa a una persona que utiliza EconoBot.
 * Implementa Serializable para poder guardar objetos en archivos.
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

// Atributos básicos
    private String nombreUsuario;
    private String contrasenna;
    private String correo;
    private double saldoActual;

// Colecciones de datos financieros del usuario
    private List<Transaccion> transacciones;   // Lista polimórfica (Ingreso y Gasto)
    private List<Ahorro> ahorros;
    private List<OpcionCompra> opcionesCompra;

/**
 * Constructor que crea un usuario con sus datos y colecciones vacías.
 */
    public Usuario(String nombreUsuario, String contrasenna, String correo) {
        this.nombreUsuario = nombreUsuario;
        this.contrasenna = contrasenna;
        this.correo = correo;
        this.saldoActual = 0.0;
        this.transacciones = new ArrayList<>();
        this.ahorros = new ArrayList<>();
        this.opcionesCompra = new ArrayList<>();
    }

// Getters y Setters 
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getContrasenna() { return contrasenna; }
    public void setContrasenna(String contrasenna) { this.contrasenna = contrasenna; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public double getSaldoActual() { return saldoActual; }
    public void setSaldoActual(double saldoActual) { this.saldoActual = saldoActual; }

    public List<Transaccion> getTransacciones() { return transacciones; }
    public List<Ahorro> getAhorros() { return ahorros; }
    public List<OpcionCompra> getOpcionesCompra() { return opcionesCompra; }



/**
 * Método para asignar la lista de transacciones desde el servidor al cargar el usuario
 * @param transacciones Lista de transacciones a asignar.
 */
    public void setTransacciones(List<Transaccion> transacciones) {
    this.transacciones = transacciones;
    }


/**
 * Agrega una transacción (ingreso o gasto) y actualiza el saldo.
 * Si es un Ingreso, se suma; si es un Gasto, se resta.
 * @param transaccion Objeto Transaccion (puede ser Ingreso o Gasto).
 */
    public void agregarTransaccion(Transaccion transaccion) {
        transacciones.add(transaccion);
        if (transaccion instanceof Ingreso) {
            saldoActual += transaccion.getMonto();
        } else if (transaccion instanceof Gasto) {
            saldoActual -= transaccion.getMonto();
        }
    }

/**
 * Calcula el total de ingresos sumando todos los montos de transacciones de tipo Ingreso.
 */
    public double getTotalIngresos() {
        double total = 0;
        for (Transaccion t : transacciones) {
            if (t instanceof Ingreso) {
                total += t.getMonto();
            }
        }
        return total;
    }

/**
 * Calcula el total de gastos sumando todos los montos de transacciones de tipo Gasto.
 */
    public double getTotalGastos() {
        double total = 0;
        for (Transaccion t : transacciones) {
            if (t instanceof Gasto) {
                total += t.getMonto();
            }
        }
        return total;
    }

/**
 * Sobrescribe equals para comparar usuarios por nombre (ignorando mayúsculas).
 * Útil para búsquedas en colecciones.
 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Usuario otro = (Usuario) obj;
        return nombreUsuario != null && nombreUsuario.equalsIgnoreCase(otro.nombreUsuario);
    }

    @Override
    public int hashCode() {
        return nombreUsuario != null ? nombreUsuario.toLowerCase().hashCode() : 0;
    }

    @Override
    public String toString() {
        return nombreUsuario + " (" + correo + ")";
    }


}