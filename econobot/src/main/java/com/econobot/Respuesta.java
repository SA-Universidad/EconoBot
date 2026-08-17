package com.econobot;

import java.io.Serializable;

/**
 * Clase que encapsula la respuesta del servidor.
 * Indica si la operación fue exitosa, un mensaje y un objeto de datos (opcional).
 */
public class Respuesta implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean exito;
    private String mensaje;
    private Object datos;  // Puede ser Usuario, List<Transaccion>, etc.

    public Respuesta(boolean exito, String mensaje) {
        this(exito, mensaje, null);
    }

    public Respuesta(boolean exito, String mensaje, Object datos) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.datos = datos;
    }

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }
    public Object getDatos() { return datos; }
}