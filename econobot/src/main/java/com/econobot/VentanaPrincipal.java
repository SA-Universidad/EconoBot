package com.econobot;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

/**
 * Ventana principal de EconoBot después del login.
 * Muestra un resumen de transacciones, totales y botones para acceder a las demás funciones.
 *
 * Cambios aplicados para la implementación de BD:
 *  -Se elimina la lógica de archivos serializados (Clase: Utilidades)
 *  -Se añadió comunicación con el servidor usando: refrescarDatos()
 *  -ScerrarSesión() ya no guarda localmente al tener datos en la BD
 *  -Se añade el botón "Refrescar Datos".
 * 
 */
public class VentanaPrincipal extends JFrame {

// Constantes de conexión al servidor
    private static final String SERVIDOR_HOST = "localhost";
    private static final int SERVIDOR_PUERTO = 9999;

// Atributos de la clase
    private Usuario usuarioActual;
    private JTable tablaTransacciones;
    private DefaultTableModel modeloTabla;
    private JLabel lblSaldo, lblIngresos, lblGastos;

// =====================================================================================
// COMENTADO POR DESUSO: 
// Ruta del archivo donde se guardan los usuarios 
// private static final String ARCHIVO_USUARIOS = "econobot_usuarios.dat";
// =====================================================================================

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

// Agregado: botón Refrescar Datos

        JButton btnRefrescar = new JButton("Refrescar Datos");
        
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");

        panelInferior.add(btnNuevaTransaccion);
        panelInferior.add(btnComparador);
        panelInferior.add(btnAhorros);
        panelInferior.add(btnRefrescar);    // Botón nuevo para refrescar los datos 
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
                new VentanaAhorros(usuarioActual, VentanaPrincipal.this).setVisible(true);
            }
        });

        
        btnRefrescar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refrescarDatos();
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

// Getter para USUARIO (Utilizado en VentanaAhorros)
public Usuario getUsuarioActual() {
return usuarioActual;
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

        lblSaldo.setText("Saldo: ₡" + String.format("%.2f", saldo));
        lblIngresos.setText("Ingresos: ₡" + String.format("%.2f", ingresos));
        lblGastos.setText("Gastos: ₡" + String.format("%.2f", gastos));
    }

/**
 * Refresca la tabla y los totales después de agregar una transacción.
 * Ahora usa sockets para actualizar desde BD
 */
    public void refrescarDatos() {
        try (Socket socket = new Socket(SERVIDOR_HOST, SERVIDOR_PUERTO);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

// Solicitar el usuario actualizado al servidor
            Peticion peticion = new Peticion("OBTENER_USUARIO", usuarioActual.getNombreUsuario());
            out.writeObject(peticion);
            out.flush();

            Respuesta respuesta = (Respuesta) in.readObject();

            if (respuesta.isExito()) {
                // Actualizar el objeto usuario con los datos frescos del servidor
                Usuario usuarioActualizado = (Usuario) respuesta.getDatos();
                usuarioActual.setSaldoActual(usuarioActualizado.getSaldoActual());
                usuarioActual.setTransacciones(usuarioActualizado.getTransacciones());
                
                // Refrescar la interfaz
                cargarTransacciones();
                actualizarTotales();
                
                // Mensaje de éxito 
                JOptionPane.showMessageDialog(this, "Datos actualizados correctamente.",
                    "Actualización", JOptionPane.INFORMATION_MESSAGE);

            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudieron refrescar los datos: " + respuesta.getMensaje(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error de conexión con el servidor: " + e.getMessage(),
                    "Error de red", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

/**
 * Cierra la sesión guardando los datos del usuario en la base de datos.
 */
    private void cerrarSesion() {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Está seguro de que desea cerrar sesión?",
                    "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new VentanaLogin().setVisible(true);
            }
        }

}
