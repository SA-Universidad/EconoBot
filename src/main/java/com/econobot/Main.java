package com.econobot;

import javax.swing.SwingUtilities;

/**
 * Clase principal que inicia la aplicación EconoBot.
 * Utiliza SwingUtilities.invokeLater para asegurar que la interfaz gráfica
 * se cree en el hilo de eventos de Swing (Event Dispatch Thread).
 * 
 * Enlace de acceso al proyecto en GitHub: https://github.com/SA-Universidad/EconoBot
 * 
 */
public class Main {

    public static void main(String[] args) {
// Ejecutar la creación de la ventana de login en el EDT
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
// Crear y mostrar la ventana de inicio de sesión
                new VentanaLogin().setVisible(true);
            }
        });
    }
}