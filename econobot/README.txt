================================================================================
                    ECONOBOT - ASISTENTE FINANCIERO PERSONAL
                    PROYECTO FINAL - PROGRAMACIÓN CLIENTE/SERVIDOR CONCURRENTE
                    UNIVERSIDAD FIDÉLITAS - SC-303
                    II CUATRIMESTRE 2026
================================================================================

1. DATOS DEL ESTUDIANTE
================================================================================
   Nombre: Suler Marcelo Álvarez Naranjo
   Carrera: Bachillerato en Ingeniería en Sistemas de Computación
   Curso: Programación Cliente/Servidor Concurrente (SC-303)
   Docente: VARGAS MONTES MARIO ALBERTO

2. DESCRIPCIÓN DEL PROYECTO
================================================================================
   EconoBot es una aplicación de escritorio Java que ayuda a las personas a 
   tomar el control de sus finanzas personales. No solo registra ingresos y 
   gastos, sino que actúa como un asistente inteligente con las siguientes 
   funciones principales:

   - Gestión de usuarios (registro e inicio de sesión).
   - Registro de transacciones (ingresos y gastos) con categorías, fechas y 
     descripciones.
   - Visualización de resumen financiero (saldo actual, total de ingresos y 
     gastos).
   - Comparación de opciones de compra utilizando indicadores de ingeniería 
     económica: VAN (Valor Actual Neto), TIR (Tasa Interna de Retorno) y 
     CAUE (Costo Anual Uniforme Equivalente).
   - Metas de ahorro (funcionalidad base para futuras extensiones).
   - Persistencia de datos mediante JDBC (MySQL) en lugar de archivos 
     serializados.
   - Arquitectura cliente-servidor con comunicación mediante sockets y 
     servidor multihilo.

3. REQUISITOS DEL SISTEMA
================================================================================
   - Java Development Kit (JDK) 8 o superior.
   - NetBeans IDE (recomendado) o cualquier IDE compatible con Java (Eclipse, 
     IntelliJ, VS Code).
   - MySQL Server 5.7 o superior (o MariaDB).
   - MySQL Connector/J (driver JDBC) incluido en el proyecto.
   - Sistema operativo: Windows, Linux o macOS (compatible con Java).

ESTRUCTURA DEL PROYECTO
================================================================================
   El proyecto está organizado en el paquete com.econobot con la siguiente 
   estructura:

   +-- com.econobot
   |   +-- Main.java                      # Punto de entrada de la aplicación
   |   +-- Usuario.java                   # Entidad Usuario (serializable)
   |   +-- Transaccion.java               # Superclase abstracta de transacciones
   |   +-- Ingreso.java                   # Subclase de Transaccion (ingreso)
   |   +-- Gasto.java                     # Subclase de Transaccion (gasto)
   |   +-- Ahorro.java                    # Entidad para metas de ahorro
   |   +-- OpcionCompra.java              # Entidad para comparación de opciones
   |   +-- Automatizacion.java            # Reglas automáticas (para extensión)
   |   +-- EconoBotException.java         # Excepción personalizada
   |   +-- Utilidades.java                # Métodos auxiliares (serialización y BD)
   |   +-- VentanaLogin.java              # GUI de inicio de sesión
   |   +-- VentanaPrincipal.java          # GUI del menú principal
   |   +-- VentanaRegistroTransaccion.java # GUI para agregar transacciones
   |   +-- VentanaComparador.java         # GUI para comparar opciones de compra
   |   +-- VentanaAhorros.java            # GUI para metas de ahorro (placeholder)
   |   +-- ServidorEconoBot.java          # Servidor (sockets + JDBC)
   |   +-- ManejadorCliente.java          # Hilo para atender a cada cliente
   +-- lib/
   |   +-- h2-2.2.224.jar                           # Driver de H2
   +-- recursos/
   +-- README.txt                         # Este archivo


CONFIGURACIÓN DE LA APLICACIÓN
================================================================================
    BASE DE DATOS (H2)
    -------------------------------------------------------------------------------
    EconoBot utiliza H2 Database Engine en modo EMBEBIDO (archivo local).
    No requiere instalación externa; el driver se incluye en el proyecto.
    -------------------------------------------------------------------------------

    CONFIGURACIÓN DE CONEXIÓN:
    ──────────────────────────────────────────────────────────────────────────────
    JDBC URL:    jdbc:h2:./econobot_db
    Driver:      org.h2.Driver
    Usuario:     sa
    Contraseña:  (vacía)
    Modo:        Embebido (archivo econobot_db.mv.db en la raíz del proyecto)
    ──────────────────────────────────────────────────────────────────────────────


INSTRUCCIONES DE EJECUCIÓN
================================================================================
   
   Abre el proyecto en NetBeans (o tu IDE).
   Agrega el driver JDBC (mysql-connector) al classpath del proyecto.
   Ejecuta primero la clase ServidorEconoBot para iniciar el servidor.
   Ejecuta la clase Main para iniciar el cliente.
   Desde el cliente, regístrate con un nuevo usuario o inicia sesión.
   Prueba las funcionalidades:
      - Registrar ingresos y gastos.
      - Ver el resumen en la tabla.
      - Comparar opciones de compra (VAN/TIR/CAUE).
      - Probar la persistencia cerrando sesión y volviendo a iniciar.

   NOTA: El servidor y el cliente pueden ejecutarse en la misma máquina 
   (localhost) o en equipos diferentes (configurando la IP del servidor en 
   el cliente).

CARACTERÍSTICAS IMPLEMENTADAS (AVANCE 2 Y PRESENTACIÓN FINAL)
================================================================================
   - Clases y objetos: Todas las entidades (Usuario, Transaccion, etc.).
   - Herencia: Ingreso y Gasto heredan de Transaccion.
   - Polimorfismo: Lista polimórfica y métodos sobrescritos (getDetalles).
   - Excepciones: EconoBotException personalizada y manejo en GUI.
   - Colecciones: ArrayList para transacciones, usuarios, etc.
   - Interfaz gráfica de usuario (Swing): JFrame, JTable, JPanel, etc.
   - Serialización: Utilidades para guardar/cargar (opcional).
   - Multihilos: Servidor multihilo para atender múltiples clientes.
   - Redes (Sockets): Comunicación cliente-servidor.
   - Bases de Datos (JDBC): Persistencia en MySQL.

HISTORIAS DE USUARIO IMPLEMENTADAS
================================================================================
   HU-01: Registro de usuarios.
   HU-02: Inicio de sesión.
   HU-03: Registro de ingresos.
   HU-04: Registro de gastos.
   HU-05: Visualización de resumen financiero.
   HU-06: Comparador de opciones de compra (VAN/TIR/CAUE).
   HU-07: Persistencia de datos en base de datos.

   Todas las historias están implementadas al 100%.

RETOS Y LECCIONES APRENDIDAS
================================================================================
    - Integrar la concurrencia en el servidor para manejar múltiples clientes 
      sin bloqueos.
    - Diseñar un esquema de base de datos relacional para las entidades del 
      proyecto.
    - Manejar la sincronización de hilos al acceder a la base de datos.
    - Gestionar excepciones de red y de base de datos de forma amigable.
    - Separar correctamente las capas: vista (GUI), controlador (lógica de 
      negocio) y modelo (BD).

ENLACE AL REPOSITORIO DE GITHUB
================================================================================
   El código fuente completo está disponible en:
   https://github.com/SA-Universidad/EconoBot

   (Asegúrate de que el repositorio sea público para que el profesor pueda 
    acceder.)


CRÉDITOS Y AGRADECIMIENTOS
================================================================================
   Este proyecto fue desarrollado como parte del curso SC-303 
   "Programación Cliente/Servidor Concurrente" de la Universidad Fidélitas.

   Agradecimientos al profesor Mario Alberto Vargas Montes por su guía y 
   acompañamiento durante el curso.

LICENCIA
================================================================================
   Este proyecto es de uso educativo y no tiene fines comerciales.
   Se permite su uso y modificación con fines académicos, siempre que se 
   cite la fuente original.

