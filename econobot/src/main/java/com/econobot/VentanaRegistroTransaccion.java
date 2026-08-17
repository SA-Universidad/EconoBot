package com.econobot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Ventana para registrar una nueva transacción (ingreso o gasto).
 * Permite seleccionar el tipo, llenar los campos y guardar.
 * 
 *  Cambios realizados:
 *   - Se eliminó la lógica de agregar localmente al usuario.
 *   - Se añadió comunicación con el servidor usando Peticion/Respuesta.
 *   - La transacción se envía al servidor, que la persiste en la BD.
 */

public class VentanaRegistroTransaccion extends JFrame {

// Constantes de conexión al servidor
    private static final String SERVIDOR_HOST = "localhost";
    private static final int SERVIDOR_PUERTO = 9999;

    private Usuario usuario;
    private VentanaPrincipal ventanaPrincipal;

    // Componentes
    private JComboBox<String> cmbTipo;
    private JTextField txtMonto;
    private JTextField txtCategoria;
    private JTextField txtFecha;
    private JTextField txtDescripcion;
    private JTextField txtFuente;      // Solo para ingresos
    private JComboBox<String> cmbTipoGasto; // Solo para gastos
    private JButton btnGuardar;
    private JButton btnCancelar;

    public VentanaRegistroTransaccion(Usuario usuario, VentanaPrincipal ventanaPrincipal) {
        this.usuario = usuario;
        this.ventanaPrincipal = ventanaPrincipal;

        setTitle("Nueva Transacción");
        setSize(450, 350);
        setLocationRelativeTo(ventanaPrincipal);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

// ============================================================
// Panel central con GridBagLayout para organización flexible
// ============================================================
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

// Fila 0: Tipo
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1;
        cmbTipo = new JComboBox<>(new String[]{"Ingreso", "Gasto"});
        panelFormulario.add(cmbTipo, gbc);

// Fila 1: Monto
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("Monto:"), gbc);
        gbc.gridx = 1;
        txtMonto = new JTextField(15);
        panelFormulario.add(txtMonto, gbc);

// Fila 2: Categoría
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1;
        txtCategoria = new JTextField(15);
        panelFormulario.add(txtCategoria, gbc);

// Fila 3: Fecha (formato yyyy-MM-dd)
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Fecha (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        txtFecha = new JTextField(LocalDate.now().toString(), 15);
        panelFormulario.add(txtFecha, gbc);

// Fila 4: Descripción
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1;
        txtDescripcion = new JTextField(15);
        panelFormulario.add(txtDescripcion, gbc);

// Fila 5: Fuente (solo ingreso) o Tipo de Gasto (solo gasto)
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lblExtra = new JLabel("Fuente:");
        panelFormulario.add(lblExtra, gbc);
        gbc.gridx = 1;
        txtFuente = new JTextField(15);
        cmbTipoGasto = new JComboBox<>(new String[]{"Fijo", "Variable", "Innecesario"});
        // Inicialmente mostrar fuente
        panelFormulario.add(txtFuente, gbc);

// ============================================================
// Panel de botones
// ============================================================
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnGuardar = new JButton("Guardar");
        btnCancelar = new JButton("Cancelar");
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        add(panelFormulario, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

// ============================================================
// Evento para cambiar el campo extra según el tipo seleccionado
// ============================================================
        cmbTipo.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
        String tipo = (String) cmbTipo.getSelectedItem();
        
// Eliminar el componente actual en la fila 5 (posiciones gbc.gridx=0, gbc.gridy=5 y gbc.gridx=1, gbc.gridy=5)
// Como usamos GridBagLayout, necesitamos reemplazar todo el panel
        panelFormulario.removeAll(); // Limpiar todo el panel y reconstruir
        panelFormulario.revalidate();
        panelFormulario.repaint();
        
// Reconstruir el formulario con el tipo seleccionado
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Fila 0: Tipo
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(cmbTipo, gbc);
        
        // Fila 1: Monto
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("Monto:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtMonto, gbc);
        
        // Fila 2: Categoría
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtCategoria, gbc);
        
        // Fila 3: Fecha
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Fecha (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtFecha, gbc);
        
        // Fila 4: Descripción
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtDescripcion, gbc);
        
        // Fila 5: Extra (Fuente o Tipo de Gasto)
        gbc.gridx = 0; gbc.gridy = 5;
        if (tipo.equals("Ingreso")) {
            panelFormulario.add(new JLabel("Fuente:"), gbc);
            gbc.gridx = 1;
            panelFormulario.add(txtFuente, gbc);
        } else {
            panelFormulario.add(new JLabel("Tipo de Gasto:"), gbc);
            gbc.gridx = 1;
            panelFormulario.add(cmbTipoGasto, gbc);
        }
        
        panelFormulario.revalidate();
        panelFormulario.repaint();
    }
});


// ============================================================
// Evento Guardar - Ahora comunica con el servidor
// ============================================================
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarTransaccion();
            }
        });

// ============================================================
// Evento Cancelar
// ============================================================

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }


/**
 * Método para guardar la transacción: Ahora utiliza sockets
 * 
 * Valida los campos, crea la transacción correspondiente y la agrega al usuario.
 */
 
    private void guardarTransaccion() {
        try {
            String tipo = (String) cmbTipo.getSelectedItem();
            double monto = Double.parseDouble(txtMonto.getText().trim());
            String categoria = txtCategoria.getText().trim();
            String fechaStr = txtFecha.getText().trim();
            String descripcion = txtDescripcion.getText().trim();

    // Validaciones locales 
            if (monto <= 0) {
                JOptionPane.showMessageDialog(this, "El monto debe ser mayor a 0.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (categoria.isEmpty() || descripcion.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Categoría y descripción son obligatorios.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            LocalDate fecha;
            try {
                fecha = LocalDate.parse(fechaStr, DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use yyyy-MM-dd.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

    // Crear la transacción     
            Transaccion transaccion;
            if (tipo.equals("Ingreso")) {
                String fuente = txtFuente.getText().trim();
                if (fuente.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Debe especificar la fuente del ingreso.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                transaccion = new Ingreso(monto, categoria, fecha, descripcion, fuente);
            } else { // Gasto
                String tipoGasto = (String) cmbTipoGasto.getSelectedItem();
                transaccion = new Gasto(monto, categoria, fecha, descripcion, tipoGasto);
            }

// ============================================================
// Agregado: Enviar la transacción al servidor
// ============================================================

            try (Socket socket = new Socket(SERVIDOR_HOST, SERVIDOR_PUERTO);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

// Determinar el tipo de operación según la clase de la transacción
                String tipoOperacion = transaccion instanceof Ingreso ? "AGREGAR_INGRESO" : "AGREGAR_GASTO";
                
// Datos a enviar: {nombreUsuario, transaccion}
                Object[] datos = {usuario.getNombreUsuario(), transaccion};
                Peticion peticion = new Peticion(tipoOperacion, datos);
                out.writeObject(peticion);
                out.flush();

// Esperar respuesta del servidor
                Respuesta respuesta = (Respuesta) in.readObject();

                if (respuesta.isExito()) {
                    // Éxito: mostrar mensaje, refrescar la ventana principal y cerrar
                    JOptionPane.showMessageDialog(this, "Transacción registrada exitosamente.",
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    
            // Refrescar la ventana principal (esto obtiene datos actualizados del servidor)
                    ventanaPrincipal.refrescarDatos();
                    
                    dispose();
                } else {
            // Error del servidor
                    JOptionPane.showMessageDialog(this,
                            "Error al guardar la transacción: " + respuesta.getMensaje(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception e) {
                // Error de conexión
                JOptionPane.showMessageDialog(this,
                        "Error de conexión con el servidor: " + e.getMessage(),
                        "Error de red", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El monto debe ser un número válido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
