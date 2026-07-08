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
    private JTextField[][] txtFlujos = new JTextField[3][10]; // Máximo 10 años
    private DefaultTableModel modeloTablaResultados;

    public VentanaComparador() {
        setTitle("Comparador de Opciones");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ============================================================
        // Panel superior con pestañas para cada opción (usamos JTabbedPane)
        // ============================================================
        JTabbedPane tabbedPane = new JTabbedPane();

        for (int i = 0; i < 3; i++) {
            JPanel panelOpcion = crearPanelOpcion(i);
            tabbedPane.addTab("Opción " + (char)('A' + i), panelOpcion);
        }

        add(tabbedPane, BorderLayout.CENTER);

        // ============================================================
        // Panel inferior: botón Calcular y tabla de resultados
        // ============================================================
        JPanel panelResultados = new JPanel(new BorderLayout());

        JButton btnCalcular = new JButton("Calcular VAN / TIR / CAUE");
        btnCalcular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calcularResultados();
            }
        });
        panelResultados.add(btnCalcular, BorderLayout.NORTH);

        // Tabla de resultados
        String[] columnas = {"Métrica", "Opción A", "Opción B", "Opción C"};
        modeloTablaResultados = new DefaultTableModel(columnas, 0);
        modeloTablaResultados.addRow(new Object[]{"VAN ($)", "", "", ""});
        modeloTablaResultados.addRow(new Object[]{"TIR (%)", "", "", ""});
        modeloTablaResultados.addRow(new Object[]{"CAUE ($)", "", "", ""});

        JTable tablaResultados = new JTable(modeloTablaResultados);
        tablaResultados.setRowHeight(30);
        tablaResultados.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollResultados = new JScrollPane(tablaResultados);
        panelResultados.add(scrollResultados, BorderLayout.CENTER);

        add(panelResultados, BorderLayout.SOUTH);
    }

    /**
     * Crea un panel para una opción de compra (con campos de entrada).
     * @param indice Índice de la opción (0,1,2)
     */
    private JPanel crearPanelOpcion(int indice) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos de la Opción " + (char)('A' + indice)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        // Nombre
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        txtNombre[indice] = new JTextField(20);
        panel.add(txtNombre[indice], gbc);

        // Precio inicial
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Precio Inicial:"), gbc);
        gbc.gridx = 1;
        txtPrecio[indice] = new JTextField(20);
        panel.add(txtPrecio[indice], gbc);

        // Tasa de interés (%)
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Tasa de Interés (%):"), gbc);
        gbc.gridx = 1;
        txtTasa[indice] = new JTextField(20);
        panel.add(txtTasa[indice], gbc);

        // Vida útil (años)
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Vida Útil (años):"), gbc);
        gbc.gridx = 1;
        txtVida[indice] = new JTextField(20);
        panel.add(txtVida[indice], gbc);

        // Valor de rescate
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Valor de Rescate:"), gbc);
        gbc.gridx = 1;
        txtRescate[indice] = new JTextField(20);
        panel.add(txtRescate[indice], gbc);

        // Flujos netos anuales (máximo 10 años)
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Flujos Netos (año 1 a 10, separados por comas):"), gbc);
        gbc.gridwidth = 1;

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        txtFlujos[indice][0] = new JTextField(40);
        panel.add(txtFlujos[indice][0], gbc);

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
                double precio = Double.parseDouble(txtPrecio[i].getText().trim());
                double tasa = Double.parseDouble(txtTasa[i].getText().trim());
                int vida = Integer.parseInt(txtVida[i].getText().trim());
                double rescate = Double.parseDouble(txtRescate[i].getText().trim());

                // Leer flujos netos (separados por coma)
                String flujoStr = txtFlujos[i][0].getText().trim();
                String[] partes = flujoStr.split(",");
                double[] flujos = new double[vida];
                for (int j = 0; j < vida && j < partes.length; j++) {
                    flujos[j] = Double.parseDouble(partes[j].trim());
                }

                opciones[i] = new OpcionCompra(nombre, precio, flujos, vida, tasa, rescate);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Error en los datos de la Opción " + (char)('A' + i) +
                        ". Verifique que todos los campos sean numéricos.",
                        "Error de entrada", JOptionPane.ERROR_MESSAGE);
                hayError = true;
                break;
            } catch (ArrayIndexOutOfBoundsException e) {
                JOptionPane.showMessageDialog(this,
                        "Error en los flujos de la Opción " + (char)('A' + i) +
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

            modeloTablaResultados.setValueAt(String.format("%.2f", van), 0, i + 1);
            modeloTablaResultados.setValueAt(tir == -1 ? "No converge" : String.format("%.2f", tir), 1, i + 1);
            modeloTablaResultados.setValueAt(String.format("%.2f", caue), 2, i + 1);
        }
    }
}