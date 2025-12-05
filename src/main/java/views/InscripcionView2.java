package views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class InscripcionView2 extends JFrame {

    // Componentes del formulario
    private JComboBox<String> cmbAlumno;
    private JComboBox<String> cmbMateria;
    private JTextField txtFecha;
    private JComboBox<String> cmbEstado;
    private JTextField txtNotaFinal;
    
    // Botones
    private JButton btnInscribir;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    
    // Tabla
    private JTable tableInscripciones;
    private DefaultTableModel modeloTabla;

    public InscripcionView2() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Gestión de Inscripciones - CU3");
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLayout(new BorderLayout(10, 10));

        // ==================== PANEL SUPERIOR (Formulario) ====================
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos de Inscripción"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1: Alumno
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Alumno:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1;
        cmbAlumno = new JComboBox<>();
        panelFormulario.add(cmbAlumno, gbc);

        // Fila 1: Materia
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        panelFormulario.add(new JLabel("Materia:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 1;
        cmbMateria = new JComboBox<>();
        panelFormulario.add(cmbMateria, gbc);

        // Fila 2: Fecha
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelFormulario.add(new JLabel("Fecha (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1;
        txtFecha = new JTextField(10);
        panelFormulario.add(txtFecha, gbc);

        // Fila 2: Estado
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0;
        panelFormulario.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 1;
        cmbEstado = new JComboBox<>(new String[]{"Inscrito", "Cursando", "Aprobado", "Reprobado", "Retirado"});
        panelFormulario.add(cmbEstado, gbc);

        // Fila 3: Nota Final
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelFormulario.add(new JLabel("Nota Final:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1;
        txtNotaFinal = new JTextField(10);
        panelFormulario.add(txtNotaFinal, gbc);

        add(panelFormulario, BorderLayout.NORTH);

        // ==================== PANEL CENTRAL (Botones) ====================
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnInscribir = new JButton("Inscribir");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnInscribir);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        add(panelBotones, BorderLayout.CENTER);

        // ==================== PANEL INFERIOR (Tabla) ====================
        String[] columnas = {"ID Alumno", "ID Materia", "Alumno", "Materia", "Fecha", "Estado", "Nota"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableInscripciones = new JTable(modeloTabla);
        
        // Ocultar columnas de IDs (pero mantenerlas para referencia)
        tableInscripciones.getColumnModel().getColumn(0).setMinWidth(0);
        tableInscripciones.getColumnModel().getColumn(0).setMaxWidth(0);
        tableInscripciones.getColumnModel().getColumn(1).setMinWidth(0);
        tableInscripciones.getColumnModel().getColumn(1).setMaxWidth(0);

        JScrollPane scrollPane = new JScrollPane(tableInscripciones);
        scrollPane.setPreferredSize(new Dimension(680, 200));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Inscripciones Registradas"));

        add(scrollPane, BorderLayout.SOUTH);
    }

    // ==================== MÉTODO PARA ACTUALIZAR TABLA ====================
    public void actualizarTabla(Object[][] datos) {
        modeloTabla.setRowCount(0);
        for (Object[] fila : datos) {
            modeloTabla.addRow(fila);
        }
    }

    // ==================== GETTERS PARA EL CONTROLLER ====================
    public JComboBox<String> getCmbAlumno() {
        return cmbAlumno;
    }

    public JComboBox<String> getCmbMateria() {
        return cmbMateria;
    }

    public JTextField getTxtFecha() {
        return txtFecha;
    }

    public JComboBox<String> getCmbEstado() {
        return cmbEstado;
    }

    public JTextField getTxtNotaFinal() {
        return txtNotaFinal;
    }

    public JButton getBtnInscribir() {
        return btnInscribir;
    }

    public JButton getBtnActualizar() {
        return btnActualizar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JTable getTableInscripciones() {
        return tableInscripciones;
    }

    public DefaultTableModel getModeloTabla() {
        return modeloTabla;
    }

    // Main para probar la vista (opcional)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new InscripcionView().setVisible(true);
        });
    }
}