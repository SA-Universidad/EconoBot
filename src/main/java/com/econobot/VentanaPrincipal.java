package com.econobot;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Ventana principal de EconoBot después del login.
 * Muestra un resumen de transacciones, totales y botones para acceder a las demás funciones.
 */
public class VentanaPrincipal extends JFrame {

    private Usuario usuarioActual;
    private JTable tablaTransacciones;
    private DefaultTableModel modeloTabla;
    private JLabel lblSaldo, lblIngresos, lblGastos;

// Ruta del archivo para guardar los datos del usuario (transacciones, etc.)
    private static final String ARCHIVO_USUARIOS = "econobot_usuarios.dat";

    public VentanaPrincipal(Usuario usuario) {
        this.usuarioActual = usuario;

        setTitle("EconoBot - " + usuario.getNombreUsuario());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Confirmar salida
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

// ============================================================
// Panel superior: saldo y totales
// ============================================================
        JPanel panelSuperior = new JPanel(new GridLayout(1, 3, 10, 10));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(new Color(230, 240, 255));

        lblSaldo = new JLabel("Saldo: ₡0.00", SwingConstants.CENTER);
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 18));
        panelSuperior.add(lblSaldo);

        lblIngresos = new JLabel("Ingresos: ₡0.00", SwingConstants.CENTER);
        lblIngresos.setFont(new Font("Arial", Font.PLAIN, 14));
        lblIngresos.setForeground(Color.BLACK);
        panelSuperior.add(lblIngresos);

        lblGastos = new JLabel("Gastos: ₡0.00", SwingConstants.CENTER);
        lblGastos.setFont(new Font("Arial", Font.PLAIN, 14));
        lblGastos.setForeground(Color.RED);
        panelSuperior.add(lblGastos);

        add(panelSuperior, BorderLayout.NORTH);

// ============================================================
// Centro: tabla de transacciones
// ============================================================
        String[] columnas = {"ID", "Tipo", "Categoría", "Monto", "Fecha", "Detalle"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaTransacciones = new JTable(modeloTabla);
        tablaTransacciones.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tablaTransacciones);
        add(scroll, BorderLayout.CENTER);

// ============================================================
// Panel inferior: botones de acción
// ============================================================
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton btnNuevaTransaccion = new JButton("Nueva Transacción");
        JButton btnComparador = new JButton("Comparador de Opciones");
        JButton btnAhorros = new JButton("Mis Ahorros");
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");

        panelInferior.add(btnNuevaTransaccion);
        panelInferior.add(btnComparador);
        panelInferior.add(btnAhorros);
        panelInferior.add(btnCerrarSesion);

        add(panelInferior, BorderLayout.SOUTH);

// ============================================================
// Eventos de botones
// ============================================================
        btnNuevaTransaccion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VentanaRegistroTransaccion(usuarioActual, VentanaPrincipal.this).setVisible(true);
            }
        });

        btnComparador.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VentanaComparador().setVisible(true);
            }
        });

        btnAhorros.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this,
                        "Funcionalidad de ahorros en desarrollo.",
                        "Próximamente", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnCerrarSesion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });

// Confirmar al cerrar la ventana
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cerrarSesion();
            }
        });

// Cargar las transacciones del usuario en la tabla
        cargarTransacciones();
        actualizarTotales();
    }

/**
 * Carga las transacciones del usuario en el modelo de la tabla.
 */
    private void cargarTransacciones() {
        modeloTabla.setRowCount(0); // Limpiar tabla
        List<Transaccion> transacciones = usuarioActual.getTransacciones();
        for (Transaccion t : transacciones) {
            Object[] fila = {
                t.getIdTransaccion(),
                t.getTipo(),
                t.getCategoria(),
                t.getMonto(),
                t.getFecha(),
                t.getDescripcion()
            };
            modeloTabla.addRow(fila);
        }
    }

/**
 * Actualiza las etiquetas de saldo, ingresos y gastos.
 */
    private void actualizarTotales() {
        double saldo = usuarioActual.getSaldoActual();
        double ingresos = usuarioActual.getTotalIngresos();
        double gastos = usuarioActual.getTotalGastos();

        lblSaldo.setText("Saldo: $" + String.format("%.2f", saldo));
        lblIngresos.setText("Ingresos: $" + String.format("%.2f", ingresos));
        lblGastos.setText("Gastos: $" + String.format("%.2f", gastos));
    }

/**
 * Refresca la tabla y los totales después de agregar una transacción.
 */
    public void refrescarDatos() {
        cargarTransacciones();
        actualizarTotales();
    }

/**
 * Cierra la sesión guardando los datos del usuario en el archivo.
 */
    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de que desea cerrar sesión?",
                "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
// Guardar todos los usuarios (incluyendo este) en el archivo
            List<Usuario> usuarios = Utilidades.cargarDesdeArchivo(ARCHIVO_USUARIOS);
// Buscar este usuario y reemplazarlo con la versión actualizada
            for (int i = 0; i < usuarios.size(); i++) {
                if (usuarios.get(i).getNombreUsuario().equalsIgnoreCase(usuarioActual.getNombreUsuario())) {
                    usuarios.set(i, usuarioActual);
                    break;
                }
            }
            Utilidades.guardarEnArchivo(ARCHIVO_USUARIOS, usuarios);
            
// Cerrar ventana principal
            dispose(); 
            new VentanaLogin().setVisible(true); // Volver al login
        }
    }
}