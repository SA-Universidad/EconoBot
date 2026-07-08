package com.econobot;

import javax.swing.*;

/**
 * Ventana para gestionar metas de ahorro (no implementada en este avance).
 * Se incluye como placeholder para futuras extensiones.
 */
public class VentanaAhorros extends JFrame {

    public VentanaAhorros() {
        setTitle("Mis Ahorros");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lbl = new JLabel("Funcionalidad en desarrollo...", SwingConstants.CENTER);
        add(lbl);
    }
}