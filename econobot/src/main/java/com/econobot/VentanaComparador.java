package com.econobot;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Ventana que permite comparar hasta 3 opciones de compra.
 * Calcula VAN, TIR y CAUE para cada una y los muestra en una tabla.
 */

public class VentanaComparador extends JFrame {

    private JTextField[] txtNombre = new JTextField[3];
    private JTextField[] txtPrecio = new JTextField[3];
    private JTextField[] txtTasa = new JTextField[3];
    private JTextField[] txtVida = new JTextField[3];
    private JTextField[] txtRescate = new JTextField[3];
    private JTextField[][] txtFlujos = new JTextField[3][10];
    private DefaultTableModel modeloTablaResultados;

    public VentanaComparador() {
        setTitle("Comparador de Opciones - EconoBot");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ============================================================
        // Panel superior con pestañas para cada opción (usamos JTabbedPane)
        // ============================================================
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        for (int i = 0; i < 3; i++) {
            JPanel panelOpcion = crearPanelOpcion(i);
            tabbedPane.addTab("Opción " + (char) ('A' + i), panelOpcion);
        }

        add(tabbedPane, BorderLayout.CENTER);

        // ============================================================
        // Panel inferior: botón Calcular y tabla de resultados
        // ============================================================
        JPanel panelResultados = new JPanel(new BorderLayout(5, 5));
        panelResultados.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Botón Calcular
        JButton btnCalcular = new JButton("Calcular VAN / TIR / CAUE");
        btnCalcular.setFont(new Font("Arial", Font.BOLD, 14));
        btnCalcular.setBackground(new Color(0, 120, 215));
        btnCalcular.setForeground(Color.WHITE);
        btnCalcular.setPreferredSize(new Dimension(300, 50));
        
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBoton.add(btnCalcular);
        panelResultados.add(panelBoton, BorderLayout.NORTH);

        // Tabla de resultados (más compacta)
        String[] columnas = {"Métrica", "Opción A", "Opción B", "Opción C"};
        modeloTablaResultados = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }
        };
        modeloTablaResultados.addRow(new Object[]{"VAN (₡)", "", "", ""});
        modeloTablaResultados.addRow(new Object[]{"TIR (%)", "", "", ""});
        modeloTablaResultados.addRow(new Object[]{"CAUE (₡)", "", "", ""});

        JTable tablaResultados = new JTable(modeloTablaResultados);
        tablaResultados.setRowHeight(35);
        tablaResultados.setFont(new Font("Arial", Font.PLAIN, 14));
        tablaResultados.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        tablaResultados.getTableHeader().setBackground(new Color(200, 220, 255));
        
        // Ajustar ancho de columnas
        tablaResultados.getColumnModel().getColumn(0).setPreferredWidth(100);
        tablaResultados.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablaResultados.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaResultados.getColumnModel().getColumn(3).setPreferredWidth(150);

        JScrollPane scrollResultados = new JScrollPane(tablaResultados);
        scrollResultados.setPreferredSize(new Dimension(600, 120)); // Altura justa para 3 filas
        panelResultados.add(scrollResultados, BorderLayout.SOUTH);

        add(panelResultados, BorderLayout.SOUTH);

        // ============================================================
        // Evento del botón Calcular
        // ============================================================
        btnCalcular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calcularResultados();
            }
        });
    }

    /**
     * Crea un panel para una opción de compra con mejor distribución.
     */
    private JPanel crearPanelOpcion(int indice) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0, 100, 200), 2),
                        "Datos de la Opción " + (char) ('A' + indice),
                        javax.swing.border.TitledBorder.CENTER,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Arial", Font.BOLD, 14)
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 0: Nombre
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Nombre del Producto:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        txtNombre[indice] = new JTextField(25);
        panel.add(txtNombre[indice], gbc);

        // Fila 1: Precio Inicial
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Precio Inicial (₡):"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 1;
        txtPrecio[indice] = new JTextField(12);
        panel.add(txtPrecio[indice], gbc);

        // Fila 1b: Tasa de Interés
        gbc.gridx = 2;
        panel.add(new JLabel("Tasa de Interés (%):"), gbc);
        gbc.gridx = 3;
        txtTasa[indice] = new JTextField(12);
        panel.add(txtTasa[indice], gbc);

        // Fila 2: Vida Útil
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Vida Útil (años):"), gbc);
        gbc.gridx = 1;
        txtVida[indice] = new JTextField(12);
        panel.add(txtVida[indice], gbc);

        // Fila 2b: Valor de Rescate
        gbc.gridx = 2;
        panel.add(new JLabel("Valor de Rescate (₡):"), gbc);
        gbc.gridx = 3;
        txtRescate[indice] = new JTextField(12);
        panel.add(txtRescate[indice], gbc);

        // Fila 3: Flujos Netos
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 4;
        panel.add(new JLabel("Flujos Netos Anuales (separados por comas, año 1 a 10):"), gbc);

        gbc.gridy = 4;
        txtFlujos[indice][0] = new JTextField(40);
        panel.add(txtFlujos[indice][0], gbc);

        // Agregar un panel de ayuda con ejemplo
        gbc.gridy = 5;
        JLabel lblAyuda = new JLabel("Ejemplo: 10000, 12000, 15000, 18000, 20000");
        lblAyuda.setFont(new Font("Arial", Font.ITALIC, 11));
        lblAyuda.setForeground(Color.GRAY);
        panel.add(lblAyuda, gbc);

        return panel;
    }

    /**
     * Lee los datos de cada opción, calcula VAN/TIR/CAUE y actualiza la tabla.
     */
    private void calcularResultados() {
        OpcionCompra[] opciones = new OpcionCompra[3];
        boolean hayError = false;

        for (int i = 0; i < 3; i++) {
            try {
                String nombre = txtNombre[i].getText().trim();
                if (nombre.isEmpty()) {
                    nombre = "Opción " + (char) ('A' + i);
                }
                
                double precio = Double.parseDouble(txtPrecio[i].getText().trim());
                double tasa = Double.parseDouble(txtTasa[i].getText().trim());
                int vida = Integer.parseInt(txtVida[i].getText().trim());
                double rescate = Double.parseDouble(txtRescate[i].getText().trim());

                if (vida <= 0 || vida > 10) {
                    JOptionPane.showMessageDialog(this,
                            "La vida útil de la Opción " + (char) ('A' + i) + 
                            " debe estar entre 1 y 10 años.",
                            "Error de entrada", JOptionPane.ERROR_MESSAGE);
                    hayError = true;
                    break;
                }

                // Leer flujos netos
                String flujoStr = txtFlujos[i][0].getText().trim();
                String[] partes = flujoStr.split(",");
                double[] flujos = new double[vida];
                for (int j = 0; j < vida && j < partes.length; j++) {
                    flujos[j] = Double.parseDouble(partes[j].trim());
                }

                opciones[i] = new OpcionCompra(nombre, precio, flujos, vida, tasa, rescate);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Error en los datos de la Opción " + (char) ('A' + i) +
                        ". Verifique que todos los campos sean numéricos.",
                        "Error de entrada", JOptionPane.ERROR_MESSAGE);
                hayError = true;
                break;
            } catch (ArrayIndexOutOfBoundsException e) {
                JOptionPane.showMessageDialog(this,
                        "Error en los flujos de la Opción " + (char) ('A' + i) +
                        ". Asegúrese de ingresar al menos tantos flujos como años de vida útil.",
                        "Error de entrada", JOptionPane.ERROR_MESSAGE);
                hayError = true;
                break;
            }
        }

        if (hayError) return;

        // Calcular y mostrar resultados
        for (int i = 0; i < 3; i++) {
            OpcionCompra op = opciones[i];
            double van = op.calcularVAN();
            double tir = op.calcularTIR();
            double caue = op.calcularCAUE();

            modeloTablaResultados.setValueAt(String.format("₡%.2f", van), 0, i + 1);
            modeloTablaResultados.setValueAt(tir == -1 ? "No converge" : String.format("%.2f%%", tir), 1, i + 1);
            modeloTablaResultados.setValueAt(String.format("₡%.2f", caue), 2, i + 1);
        }
    }
}
