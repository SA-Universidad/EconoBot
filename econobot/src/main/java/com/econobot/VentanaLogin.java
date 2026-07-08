package com.econobot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Ventana de inicio de sesión de EconoBot.
 * Permite a los usuarios existentes autenticarse o a los nuevos registrarse.
 */
public class VentanaLogin extends JFrame {

// Componentes de la interfaz
    private JTextField txtUsuario;
    private JPasswordField txtContrasenna;
    private JButton btnIniciarSesion;
    private JButton btnRegistrar;

// Ruta del archivo donde se guardan los usuarios
    private static final String ARCHIVO_USUARIOS = "econobot_usuarios.dat";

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
 * Autentica al usuario contra el archivo de usuarios serializado.
 * Si las credenciales son correctas, abre la ventana principal.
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

// Cargar lista de usuarios desde el archivo
        List<Usuario> usuarios = Utilidades.cargarDesdeArchivo(ARCHIVO_USUARIOS);

// Buscar el usuario
        Usuario encontrado = null;
        for (Usuario u : usuarios) {
            if (u.getNombreUsuario().equalsIgnoreCase(usuario) &&
                u.getContrasenna().equals(contrasenna)) {
                encontrado = u;
                break;
            }
        }

        if (encontrado != null) {
// Autenticación exitosa: abrir ventana principal
            new VentanaPrincipal(encontrado).setVisible(true);
            dispose(); // Cerrar login
        } else {
            JOptionPane.showMessageDialog(this,
                    "Usuario o contraseña incorrectos.",
                    "Acceso denegado",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

/**
 * Registra un nuevo usuario: pide datos en un diálogo y lo guarda en el archivo.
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

// Cargar usuarios existentes
            List<Usuario> usuarios = Utilidades.cargarDesdeArchivo(ARCHIVO_USUARIOS);

// Verificar duplicado
            for (Usuario u : usuarios) {
                if (u.getNombreUsuario().equalsIgnoreCase(usuario)) {
                    JOptionPane.showMessageDialog(this, "El nombre de usuario ya existe.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

// Crear y agregar el nuevo usuario
            Usuario nuevo = new Usuario(usuario, contrasenna, correo);
            usuarios.add(nuevo);

// Guardar en archivo
            if (Utilidades.guardarEnArchivo(ARCHIVO_USUARIOS, usuarios)) {
                JOptionPane.showMessageDialog(this, "Usuario registrado exitosamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
// Opcional: limpiar campos de login
                txtUsuario.setText(usuario);
                txtContrasenna.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar el usuario.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
