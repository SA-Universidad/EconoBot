package com.econobot;

import java.io.Serializable;

/**
 * Clase que encapsula una petición del cliente al servidor.
 * Contiene el tipo de operación y los datos necesarios.
 * 
 * Tipos de operación:
 *   - LOGIN:       nombreUsuario, contrasenna
 *   - REGISTRAR:   nombreUsuario, contrasenna, correo
 *   - AGREGAR_INGRESO:   Transaccion (Ingreso)
 *   - AGREGAR_GASTO:     Transaccion (Gasto)
 *   - OBTENER_TRANSACCIONES:  nombreUsuario
 *   - OBTENER_USUARIO:   nombreUsuario (para recargar datos)
 * 
 * Todos los objetos se envían serializados a través del socket.
 */

public class Peticion implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tipoOperacion;
    private Object datos;  // Puede ser String, Usuario, Transaccion, etc.

    public Peticion(String tipoOperacion, Object datos) {
        this.tipoOperacion = tipoOperacion;
        this.datos = datos;
    }

    public String getTipoOperacion() { return tipoOperacion; }
    public Object getDatos() { return datos; }
}