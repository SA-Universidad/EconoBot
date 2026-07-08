package com.econobot;

/**
 * Excepción propia de la aplicación EconoBot.
 * Extiende Exception para ser una excepción checked, obligando a manejarla.
 * Se usa para errores de negocio: usuario no encontrado, datos inválidos, etc.
 */
public class EconoBotException extends Exception {

    /**
     * Constructor con mensaje descriptivo.
     * @param mensaje Descripción del error.
     */
    public EconoBotException(String mensaje) {
        super(mensaje);
    }

    /**
     * Constructor con mensaje y causa original.
     * @param mensaje Descripción del error.
     * @param causa Excepción original que provocó este error.
     */
    public EconoBotException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}