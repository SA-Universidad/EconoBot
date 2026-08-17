package com.econobot;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Ventana para gestionar metas de ahorro.
 * Permite crear, eliminar y agregar dinero a metas de ahorro.
 */

public class VentanaAhorros extends JFrame {

    private Usuario usuario;
    private VentanaPrincipal ventanaPrincipal;

    private JTable tablaAhorros;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombreMeta;
    private JTextField txtMontoObjetivo;
    private JTextField txtFechaLimite;
    private JTextField txtMontoAgregar;
    private JButton btnAgregarMeta;
    private JButton btnEliminarMeta;
    private JButton btnAgregarDinero;
    private JButton btnCerrar;

    public VentanaAhorros(Usuario usuario, VentanaPrincipal ventanaPrincipal) {
        this.usuario = usuario;
        this.ventanaPrincipal = ventanaPrincipal;

        setTitle("Mis Ahorros - EconoBot");
        setSize(700, 500);
        setLocationRelativeTo(ventanaPrincipal);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

// ============================================================
// Panel superior: formulario para crear nueva meta
// ============================================================
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Nueva Meta de Ahorro"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 0: Nombre
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        txtNombreMeta = new JTextField(15);
        panelFormulario.add(txtNombreMeta, gbc);

        // Fila 1: Monto Objetivo
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("Monto Objetivo (₡):"), gbc);
        gbc.gridx = 1;
        txtMontoObjetivo = new JTextField(15);
        panelFormulario.add(txtMontoObjetivo, gbc);

        // Fila 2: Fecha Límite
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Fecha Límite (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        txtFechaLimite = new JTextField(LocalDate.now().plusMonths(6).toString(), 15);
        panelFormulario.add(txtFechaLimite, gbc);

        // Botón Agregar Meta
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        btnAgregarMeta = new JButton("Agregar Meta");
        panelFormulario.add(btnAgregarMeta, gbc);

        add(panelFormulario, BorderLayout.NORTH);

// ============================================================
// Centro: tabla de ahorros
// ============================================================
        String[] columnas = {"ID", "Nombre", "Objetivo (₡)", "Ahorrado (₡)", "Avance (%)", "Fecha Límite"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaAhorros = new JTable(modeloTabla);
        tablaAhorros.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tablaAhorros);
        add(scroll, BorderLayout.CENTER);

// ============================================================
// Panel inferior: acciones
// ============================================================
        JPanel panelAcciones = new JPanel(new BorderLayout());
        panelAcciones.setBorder(BorderFactory.createTitledBorder("Acciones"));

// Sub-panel para agregar dinero
        JPanel panelAgregarDinero = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAgregarDinero.add(new JLabel("Monto a agregar (₡):"));
        txtMontoAgregar = new JTextField(10);
        panelAgregarDinero.add(txtMontoAgregar);
        btnAgregarDinero = new JButton("Agregar a seleccionado");
        panelAgregarDinero.add(btnAgregarDinero);
        panelAcciones.add(panelAgregarDinero, BorderLayout.CENTER);

// Botones Eliminar y Cerrar
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnEliminarMeta = new JButton("Eliminar Meta Seleccionada");
        btnCerrar = new JButton("Cerrar");
        panelBotones.add(btnEliminarMeta);
        panelBotones.add(btnCerrar);
        panelAcciones.add(panelBotones, BorderLayout.SOUTH);

        add(panelAcciones, BorderLayout.SOUTH);

// ============================================================
// Eventos
// ============================================================
        btnAgregarMeta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarMeta();
            }
        });

        btnAgregarDinero.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarDinero();
            }
        });

        btnEliminarMeta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarMeta();
            }
        });

        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        // Cargar los ahorros del usuario
        cargarAhorros();
    }

// ================================================================
// MÉTODOS DE NEGOCIO
// ================================================================

    /**
     * Carga los ahorros del usuario en la tabla.
     */
    private void cargarAhorros() {
        modeloTabla.setRowCount(0);
        for (Ahorro a : usuario.getAhorros()) {
            Object[] fila = {
                a.getIdAhorro(),
                a.getNombreMeta(),
                a.getMontoObjetivo(),
                a.getMontoActual(),
                String.format("%.1f", a.calcularPorcentajeAvance()) + "%",
                a.getFechaLimite()
            };
            modeloTabla.addRow(fila);
        }
    }

    /**
     * Agrega una nueva meta de ahorro.
     */
    private void agregarMeta() {
        String nombre = txtNombreMeta.getText().trim();
        String montoStr = txtMontoObjetivo.getText().trim();
        String fechaStr = txtFechaLimite.getText().trim();

        if (nombre.isEmpty() || montoStr.isEmpty() || fechaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double montoObjetivo;
        try {
            montoObjetivo = Double.parseDouble(montoStr);
            if (montoObjetivo <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El monto objetivo debe ser un número mayor a 0.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate fechaLimite;
        try {
            fechaLimite = LocalDate.parse(fechaStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Fecha inválida. Use el formato yyyy-MM-dd.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Crear y agregar la meta
        Ahorro nuevo = new Ahorro(nombre, montoObjetivo, fechaLimite);
        usuario.getAhorros().add(nuevo);

        // Refrescar tabla
        cargarAhorros();
        
        // Limpiar campos
        txtNombreMeta.setText("");
        txtMontoObjetivo.setText("");
        txtFechaLimite.setText(LocalDate.now().plusMonths(6).toString());
        txtNombreMeta.requestFocus();

        JOptionPane.showMessageDialog(this, "Meta de ahorro creada exitosamente.",
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Agrega dinero a la meta de ahorro seleccionada.
     */
    private void agregarDinero() {
        int filaSeleccionada = tablaAhorros.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una meta de ahorro.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String montoStr = txtMontoAgregar.getText().trim();
        if (montoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el monto a agregar.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(montoStr);
            if (monto <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El monto debe ser un número mayor a 0.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Obtener la meta seleccionada
        int idAhorro = (int) modeloTabla.getValueAt(filaSeleccionada, 0);
        Ahorro metaSeleccionada = null;
        for (Ahorro a : usuario.getAhorros()) {
            if (a.getIdAhorro() == idAhorro) {
                metaSeleccionada = a;
                break;
            }
        }

        if (metaSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Error al encontrar la meta.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Agregar el dinero
        boolean agregado = metaSeleccionada.agregarAlAhorro(monto);
        if (agregado) {
            cargarAhorros();
            txtMontoAgregar.setText("");
            JOptionPane.showMessageDialog(this, 
                    "Dinero agregado exitosamente.\n" +
                    "Progreso: " + String.format("%.1f", metaSeleccionada.calcularPorcentajeAvance()) + "%",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se puede agregar más dinero del objetivo.\n" +
                    "Faltan: ₡" + (metaSeleccionada.getMontoObjetivo() - metaSeleccionada.getMontoActual()),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Elimina la meta de ahorro seleccionada.
     */
    private void eliminarMeta() {
        int filaSeleccionada = tablaAhorros.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una meta de ahorro para eliminar.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de que desea eliminar esta meta de ahorro?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int idAhorro = (int) modeloTabla.getValueAt(filaSeleccionada, 0);
            Ahorro metaEliminar = null;
            for (Ahorro a : usuario.getAhorros()) {
                if (a.getIdAhorro() == idAhorro) {
                    metaEliminar = a;
                    break;
                }
            }
            if (metaEliminar != null) {
                usuario.getAhorros().remove(metaEliminar);
                cargarAhorros();
                JOptionPane.showMessageDialog(this, "Meta eliminada correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}