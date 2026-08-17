package com.econobot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Ventana de inicio de sesión de EconoBot.
 * Permite a los usuarios existentes autenticarse o a los nuevos registrarse.
 * 
 * Cambios aplicados para la implementación de BD:
 *  -Se elimina la lógica de archivos serializados (Clase: Utilidades)
 *  -Se añadió comunicación con el servidor usando las clases de petición y respuesta
 *  -Se añaden constantes de conexión host y puerto
 * 
 */
public class VentanaLogin extends JFrame {

// Constantes de conexión al servidor
    private static final String SERVIDOR_HOST = "localhost";
    private static final int SERVIDOR_PUERTO = 9999;
    

// Componentes de la interfaz
    private JTextField txtUsuario;
    private JPasswordField txtContrasenna;
    private JButton btnIniciarSesion;
    private JButton btnRegistrar;

// =====================================================================================
// COMENTADO POR DESUSO: 
// Ruta del archivo donde se guardan los usuarios 
// private static final String ARCHIVO_USUARIOS = "econobot_usuarios.dat";
// =====================================================================================

    public VentanaLogin() {
        setTitle("EconoBot - Inicio de Sesión");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

    // Panel con GridLayout para campos
        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 10, 10));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        panelCampos.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panelCampos.add(txtUsuario);

        panelCampos.add(new JLabel("Contraseña:"));
        txtContrasenna = new JPasswordField();
        panelCampos.add(txtContrasenna);

// Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnIniciarSesion = new JButton("Iniciar Sesión");
        btnRegistrar = new JButton("Registrarse");
        panelBotones.add(btnIniciarSesion);
        panelBotones.add(btnRegistrar);

        add(panelCampos, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

// ============================================================
// Evento del botón "Iniciar Sesión"
// ============================================================
        btnIniciarSesion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                autenticarUsuario();
            }
        });

// ============================================================
// Evento del botón "Registrarse"
// ============================================================
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarNuevoUsuario();
            }
        });
    }

/**
 * Autentica al usuario enviando credenciales al servidor mediante sockets.
 * Si el login es exitoso, recibe el objeto Usuario y abre la ventana principal.
 */

    private void autenticarUsuario() {
        String usuario = txtUsuario.getText().trim();
        String contrasenna = new String(txtContrasenna.getPassword()).trim();

        if (usuario.isEmpty() || contrasenna.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debe ingresar usuario y contraseña.",
                    "Campos incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

/** 
 * 
 * Agregado para el avance final: Comunicación con el servidor vía socket
 * 
 * 
*/
    
    try (Socket socket = new Socket(SERVIDOR_HOST, SERVIDOR_PUERTO);
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

// Crear y enviar la petición de login
// El formato de datos es: String[] {nombreUsuario, contrasenna}
        Peticion peticion = new Peticion("LOGIN", new String[]{usuario, contrasenna});
        out.writeObject(peticion);
        out.flush();

// Esperar respuesta del servidor
        Respuesta respuesta = (Respuesta) in.readObject();

        if (respuesta.isExito()) {
            // Extraer el objeto Usuario de la respuesta
            Usuario usuarioObj = (Usuario) respuesta.getDatos();
            // Abrir la ventana principal
            new VentanaPrincipal(usuarioObj).setVisible(true);
            // Cerrar la ventana de login
            dispose();
        } else {
            // Mostrar mensaje de error del servidor
            JOptionPane.showMessageDialog(this,
                    respuesta.getMensaje(),
                    "Acceso denegado",
                    JOptionPane.ERROR_MESSAGE);
        }

    } catch (Exception e) {
        // Error de conexión: servidor no disponible
        JOptionPane.showMessageDialog(this,
                "Error de conexión con el servidor.\n" +
                "Asegúrese de que el servidor esté ejecutándose.\n" +
                "Detalle: " + e.getMessage(),
                "Error de red",
                JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}

/**
 * Registra un nuevo usuario: pide datos en un diálogo y lo guarda en el archivo.
 * Modificado para usar sockets
 */
    private void registrarNuevoUsuario() {
        // Crear un panel para el formulario de registro
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Usuario:"));
        JTextField txtNuevoUsuario = new JTextField(15);
        panel.add(txtNuevoUsuario);
        panel.add(new JLabel("Contraseña:"));
        JPasswordField txtNuevaContra = new JPasswordField(15);
        panel.add(txtNuevaContra);
        panel.add(new JLabel("Correo:"));
        JTextField txtCorreo = new JTextField(15);
        panel.add(txtCorreo);

        int opcion = JOptionPane.showConfirmDialog(this, panel,
                "Registro de nuevo usuario", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (opcion == JOptionPane.OK_OPTION) {
            String usuario = txtNuevoUsuario.getText().trim();
            String contrasenna = new String(txtNuevaContra.getPassword()).trim();
            String correo = txtCorreo.getText().trim();

// Validaciones
            if (usuario.isEmpty() || contrasenna.isEmpty() || correo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!correo.contains("@")) {
                JOptionPane.showMessageDialog(this, "Correo inválido (debe contener @).",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (contrasenna.length() < 6) {
                JOptionPane.showMessageDialog(this, "La contraseña debe tener al menos 6 caracteres.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

/** 
 * Enviar datos del usuario al servidor
 */ 

    try (Socket socket = new Socket(SERVIDOR_HOST, SERVIDOR_PUERTO);
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

// Petición de registro: datos = String[] {nombre, contrasenna, correo}
            Peticion peticion = new Peticion("REGISTRAR", new String[]{usuario, contrasenna, correo});
            out.writeObject(peticion);
            out.flush();

            Respuesta respuesta = (Respuesta) in.readObject();

// Mostrar el mensaje del servidor
            JOptionPane.showMessageDialog(this,
                    respuesta.getMensaje(),
                    respuesta.isExito() ? "Éxito" : "Error",
                    respuesta.isExito() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

            if (respuesta.isExito()) {
                // Rellenar el campo de usuario en el login para comodidad
                txtUsuario.setText(usuario);
                txtContrasenna.setText("");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error de conexión con el servidor: " + e.getMessage(),
                    "Error de red",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
}
