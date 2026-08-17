package com.econobot;

import java.io.*;
import java.net.Socket;

/**
 * Se ejecuta en un hilo separado para manejar la comunicación con un cliente.
 * Lee la petición, la procesa usando el servidor (ServidorEconoBot) y envía la respuesta.
 */
public class ManejadorCliente implements Runnable {

    private Socket socket;
    private ServidorEconoBot servidor;

    public ManejadorCliente(Socket socket, ServidorEconoBot servidor) {
        this.socket = socket;
        this.servidor = servidor;
    }

    @Override
    public void run() {
        try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {

            Peticion peticion = (Peticion) in.readObject();
            servidor.agregarLog("Petición: " + peticion.getTipoOperacion());

            Respuesta respuesta = procesarPeticion(peticion);
            out.writeObject(respuesta);
            out.flush();

        } catch (IOException | ClassNotFoundException e) {
            servidor.agregarLog("Error con cliente: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    /**
     * Procesa la petición según su tipo.
     */
    private Respuesta procesarPeticion(Peticion peticion) {
        String tipo = peticion.getTipoOperacion();
        Object datos = peticion.getDatos();

        switch (tipo) {
            case "REGISTRAR":
                if (datos instanceof String[]) {
                    String[] info = (String[]) datos;
                    boolean ok = servidor.registrarUsuario(info[0], info[1], info[2]);
                    return new Respuesta(ok, ok ? "Usuario registrado" : "Usuario ya existe");
                }
                break;

            case "LOGIN":
                if (datos instanceof String[]) {
                    String[] cred = (String[]) datos;
                    Usuario u = servidor.autenticarUsuario(cred[0], cred[1]);
                    if (u != null) {
                        return new Respuesta(true, "Login exitoso", u);
                    } else {
                        return new Respuesta(false, "Credenciales incorrectas");
                    }
                }
                break;

            case "AGREGAR_INGRESO":
            case "AGREGAR_GASTO":
                if (datos instanceof Object[]) {
                    Object[] arr = (Object[]) datos;
                    String nombreUsuario = (String) arr[0];
                    Transaccion trans = (Transaccion) arr[1];
                    boolean ok = servidor.guardarTransaccion(nombreUsuario, trans);
                    return new Respuesta(ok, ok ? "Transacción guardada" : "Error al guardar");
                }
                break;

            case "OBTENER_USUARIO":
                if (datos instanceof String) {
                    Usuario u = servidor.obtenerUsuario((String) datos);
                    if (u != null) {
                        return new Respuesta(true, "Usuario obtenido", u);
                    } else {
                        return new Respuesta(false, "Usuario no encontrado");
                    }
                }
                break;
        }
        return new Respuesta(false, "Operación no reconocida");
    }
}