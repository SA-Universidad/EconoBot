/** 
 * 
 * 
 * ============================================================
 * 
 *    CLASE EN DESUSO - SE MANTIENE PARA TENER TRAZABILIDAD
 * 
 * ============================================================
 * 
 * 
 */

package com.econobot;

import java.io.*;
import java.util.List;

/**
 * Clase con métodos estáticos para manejo de serialización y otras utilidades.
 */
public class Utilidades {

/**
 * Guarda una lista de objetos serializables en un archivo.
 * @param ruta Ruta del archivo.
 * @param datos Lista a guardar.
 * @param <T> Tipo de objetos en la lista (debe ser Serializable).
 * @return true si se guardó correctamente, false en caso de error.
 */
    public static <T> boolean guardarEnArchivo(String ruta, List<T> datos) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ruta))) {
            oos.writeObject(datos);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

/**
 * Carga una lista de objetos serializables desde un archivo.
 * @param ruta Ruta del archivo.
 * @param <T> Tipo de objetos en la lista.
 * @return Lista cargada, o una lista vacía si hay error o el archivo no existe.
 */
    @SuppressWarnings("unchecked")
    public static <T> List<T> cargarDesdeArchivo(String ruta) {
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return new java.util.ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

/**
 * Verifica si un archivo existe.
 */
    public static boolean existeArchivo(String ruta) {
        return new File(ruta).exists();
    }
}
