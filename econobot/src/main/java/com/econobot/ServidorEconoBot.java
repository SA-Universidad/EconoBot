package com.econobot;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Servidor de EconoBot.
 * Escucha en un puerto fijo (9999) y atiende peticiones de múltiples clientes.
 * Utiliza una base de datos H2 (archivo) para persistencia.
 * 
 * Requiere el driver H2 (h2-*.jar) en el classpath.
 * La base de datos se crea automáticamente en el directorio de trabajo con el nombre econobot_db.
 */
public class ServidorEconoBot extends JFrame {

    // Componentes de la interfaz del servidor
    private JTextArea txtLog;
    private JButton btnIniciar, btnDetener;
    private JLabel lblEstado;

    // Variables del servidor
    private ServerSocket serverSocket;
    private boolean servidorActivo = false;
    private Thread hiloAceptador;

    private static final int PUERTO = 9999;
    private static final String DB_URL = "jdbc:h2:./econobot_db;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "";

    public ServidorEconoBot() {
        setTitle("Servidor EconoBot");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel superior
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblEstado = new JLabel("Servidor: DETENIDO");
        lblEstado.setFont(new Font("Arial", Font.BOLD, 14));
        lblEstado.setForeground(Color.RED);
        panelSuperior.add(lblEstado);

        btnIniciar = new JButton("Iniciar Servidor");
        btnDetener = new JButton("Detener Servidor");
        btnDetener.setEnabled(false);
        panelSuperior.add(btnIniciar);
        panelSuperior.add(btnDetener);
        add(panelSuperior, BorderLayout.NORTH);

        // Área de logs
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtLog);
        add(scroll, BorderLayout.CENTER);

        // Acciones de botones
        btnIniciar.addActionListener(e -> iniciarServidor());
        btnDetener.addActionListener(e -> detenerServidor());

        agregarLog("Servidor EconoBot listo. Presione 'Iniciar Servidor'.");
    }

    /**
     * Inicia el servidor y crea las tablas de la base de datos si no existen.
     */
    private void iniciarServidor() {
        if (servidorActivo) {
            agregarLog("El servidor ya está en ejecución.");
            return;
        }

        try {
            // Inicializar base de datos
            inicializarBaseDatos();

            serverSocket = new ServerSocket(PUERTO);
            servidorActivo = true;
            actualizarEstado();

            btnIniciar.setEnabled(false);
            btnDetener.setEnabled(true);

            agregarLog("Servidor iniciado en el puerto " + PUERTO + " (BD: " + DB_URL + ")");

            hiloAceptador = new Thread(() -> aceptarConexiones());
            hiloAceptador.start();

        } catch (IOException e) {
            agregarLog("Error al iniciar servidor: " + e.getMessage());
        }
    }

    /**
     * Crea las tablas necesarias si no existen.
     */
    private void inicializarBaseDatos() {
        String sqlUsuario = "CREATE TABLE IF NOT EXISTS usuario (" +
                "nombre_usuario VARCHAR(50) PRIMARY KEY, " +
                "contrasenna VARCHAR(100) NOT NULL, " +
                "correo VARCHAR(100) NOT NULL, " +
                "saldo_actual DOUBLE DEFAULT 0.0" +
                ")";
        String sqlTransaccion = "CREATE TABLE IF NOT EXISTS transaccion (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "nombre_usuario VARCHAR(50) NOT NULL, " +
                "tipo VARCHAR(10) NOT NULL, " +
                "monto DOUBLE NOT NULL, " +
                "categoria VARCHAR(50) NOT NULL, " +
                "fecha DATE NOT NULL, " +
                "descripcion VARCHAR(200), " +
                "fuente VARCHAR(50), " +
                "tipo_gasto VARCHAR(20), " +
                "FOREIGN KEY (nombre_usuario) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE" +
                ")";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sqlUsuario);
            stmt.executeUpdate(sqlTransaccion);
            agregarLog("Base de datos inicializada correctamente.");
        } catch (SQLException e) {
            agregarLog("Error al inicializar BD: " + e.getMessage());
        }
    }

    /**
     * Bucle principal que acepta conexiones de clientes.
     */
    private void aceptarConexiones() {
        while (servidorActivo) {
            try {
                Socket clienteSocket = serverSocket.accept();
                agregarLog("Cliente conectado desde " + clienteSocket.getInetAddress().getHostAddress());

                ManejadorCliente manejador = new ManejadorCliente(clienteSocket, this);
                new Thread(manejador).start();
            } catch (IOException e) {
                if (servidorActivo) {
                    agregarLog("Error aceptando conexión: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Detiene el servidor.
     */
    private void detenerServidor() {
        if (!servidorActivo) return;
        servidorActivo = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            agregarLog("Error al cerrar servidor: " + e.getMessage());
        }
        actualizarEstado();
        btnIniciar.setEnabled(true);
        btnDetener.setEnabled(false);
        agregarLog("Servidor detenido.");
    }

    private void actualizarEstado() {
        if (servidorActivo) {
            lblEstado.setText("Servidor: ACTIVO");
            lblEstado.setForeground(Color.GREEN);
        } else {
            lblEstado.setText("Servidor: DETENIDO");
            lblEstado.setForeground(Color.RED);
        }
    }

    /**
     * Agrega un mensaje al log (seguro para hilos).
     */
    public void agregarLog(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            java.time.LocalDateTime ahora = java.time.LocalDateTime.now();
            String timestamp = ahora.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
            txtLog.append("[" + timestamp + "] " + mensaje + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        });
    }

    // ================================================================
    // MÉTODOS DE NEGOCIO QUE USAN JDBC (llamados desde ManejadorCliente)
    // ================================================================

    /**
     * Registra un nuevo usuario en la BD.
     * @return true si se registró, false si el usuario ya existe.
     */
    public synchronized boolean registrarUsuario(String nombre, String contrasenna, String correo) {
        String sql = "INSERT INTO usuario (nombre_usuario, contrasenna, correo) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, contrasenna);
            ps.setString(3, correo);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 23505) { // Violación de clave única (H2)
                return false;
            }
            agregarLog("Error en registrarUsuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Autentica a un usuario.
     * @return Usuario completo si existe, null si no.
     */
    public synchronized Usuario autenticarUsuario(String nombre, String contrasenna) {
        String sql = "SELECT * FROM usuario WHERE nombre_usuario = ? AND contrasenna = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, contrasenna);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String correo = rs.getString("correo");
                double saldo = rs.getDouble("saldo_actual");
                Usuario u = new Usuario(nombre, contrasenna, correo);
                u.setSaldoActual(saldo);
                // Cargar transacciones
                u.setTransacciones(cargarTransacciones(nombre));
                return u;
            }
        } catch (SQLException e) {
            agregarLog("Error en autenticarUsuario: " + e.getMessage());
        }
        return null;
    }

    /**
     * Carga las transacciones de un usuario desde la BD.
     */
    private List<Transaccion> cargarTransacciones(String nombreUsuario) {
        List<Transaccion> lista = new ArrayList<>();
        String sql = "SELECT * FROM transaccion WHERE nombre_usuario = ? ORDER BY fecha DESC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                double monto = rs.getDouble("monto");
                String categoria = rs.getString("categoria");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                String descripcion = rs.getString("descripcion");
                String fuente = rs.getString("fuente");
                String tipoGasto = rs.getString("tipo_gasto");

                Transaccion t;
                if ("Ingreso".equals(tipo)) {
                    t = new Ingreso(monto, categoria, fecha, descripcion, fuente != null ? fuente : "");
                } else {
                    t = new Gasto(monto, categoria, fecha, descripcion, tipoGasto != null ? tipoGasto : "Variable");
                }
                // Asignar el ID real de la BD (opcional)
                lista.add(t);
            }
        } catch (SQLException e) {
            agregarLog("Error cargando transacciones: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Guarda una transacción en la BD.
     * @param nombreUsuario  Dueño de la transacción.
     * @param transaccion    Objeto Transaccion (Ingreso o Gasto).
     * @return true si se guardó correctamente.
     */
    public synchronized boolean guardarTransaccion(String nombreUsuario, Transaccion transaccion) {
        String sql = "INSERT INTO transaccion (nombre_usuario, tipo, monto, categoria, fecha, descripcion, fuente, tipo_gasto) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, transaccion.getTipo());
            ps.setDouble(3, transaccion.getMonto());
            ps.setString(4, transaccion.getCategoria());
            ps.setDate(5, Date.valueOf(transaccion.getFecha()));
            ps.setString(6, transaccion.getDescripcion());

            if (transaccion instanceof Ingreso) {
                ps.setString(7, ((Ingreso) transaccion).getFuente());
                ps.setString(8, null);
            } else if (transaccion instanceof Gasto) {
                ps.setString(7, null);
                ps.setString(8, ((Gasto) transaccion).getTipoGasto());
            } else {
                ps.setString(7, null);
                ps.setString(8, null);
            }

            ps.executeUpdate();

            // Actualizar el saldo del usuario
            actualizarSaldo(nombreUsuario);

            return true;
        } catch (SQLException e) {
            agregarLog("Error guardando transacción: " + e.getMessage());
            return false;
        }
    }

    /**
     * Recalcula el saldo de un usuario sumando todos sus ingresos y restando gastos.
     */
    private void actualizarSaldo(String nombreUsuario) {
        String sqlSuma = "SELECT SUM(monto) FROM transaccion WHERE nombre_usuario = ? AND tipo = 'Ingreso'";
        String sqlResta = "SELECT SUM(monto) FROM transaccion WHERE nombre_usuario = ? AND tipo = 'Gasto'";
        double ingresos = 0, gastos = 0;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            try (PreparedStatement ps = conn.prepareStatement(sqlSuma)) {
                ps.setString(1, nombreUsuario);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) ingresos = rs.getDouble(1);
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlResta)) {
                ps.setString(1, nombreUsuario);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) gastos = rs.getDouble(1);
            }
            double saldo = ingresos - gastos;
            String update = "UPDATE usuario SET saldo_actual = ? WHERE nombre_usuario = ?";
            try (PreparedStatement ps = conn.prepareStatement(update)) {
                ps.setDouble(1, saldo);
                ps.setString(2, nombreUsuario);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            agregarLog("Error actualizando saldo: " + e.getMessage());
        }
    }

    /**
     * Obtiene el objeto Usuario completo (incluyendo transacciones) para un nombre.
     * Se usa para refrescar datos en el cliente.
     */
    public synchronized Usuario obtenerUsuario(String nombreUsuario) {
        String sql = "SELECT * FROM usuario WHERE nombre_usuario = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String correo = rs.getString("correo");
                double saldo = rs.getDouble("saldo_actual");
                Usuario u = new Usuario(nombreUsuario, "", correo); // contraseña no se envía de vuelta
                u.setSaldoActual(saldo);
                u.setTransacciones(cargarTransacciones(nombreUsuario));
                return u;
            }
        } catch (SQLException e) {
            agregarLog("Error obteniendo usuario: " + e.getMessage());
        }
        return null;
    }

    // Método main para ejecutar el servidor
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServidorEconoBot().setVisible(true));
    }
}