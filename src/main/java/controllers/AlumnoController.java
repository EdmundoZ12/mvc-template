package controllers;

import models.Alumno;
import views.AlumnoView;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class AlumnoController {

    private Alumno modelo;
    private AlumnoView vista;

    public AlumnoController() {
        this.modelo = new Alumno();
        this.vista = new AlumnoView();
        this.vista.setVisible(true);
        initEvents();
        cargarAlumnos();
        generarNuevoCodigo();
    }

    private void initEvents() {
        vista.getBtnAgregar().addActionListener(e -> agregarAlumno());
        vista.getBtnActualizar().addActionListener(e -> actualizarAlumno());
        vista.getBtnEliminar().addActionListener(e -> eliminarAlumno());
        vista.getBtnLimpiar().addActionListener(e -> limpiarCampos());
        vista.getTableAlumnos().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                seleccionarAlumno();
            }
        });
    }

    public void agregarAlumno() {
        if (validarCampos()) {
            modelo.setCodigo(vista.getTxtCodigo().getText());
            modelo.setNombre(vista.getTxtNombre().getText());
            modelo.setApellido(vista.getTxtApellido().getText());
            modelo.setEmail(vista.getTxtEmail().getText());
            modelo.setTelefono(vista.getTxtTelefono().getText());
            modelo.setFechaNacimiento(vista.getTxtFechaNacimiento().getText());
            modelo.setEstado(true);

            if (modelo.insertarAlumno()) {
                JOptionPane.showMessageDialog(vista, "Alumno agregado correctamente");
                limpiarCampos();
                cargarAlumnos();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al agregar alumno", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void actualizarAlumno() {
        if (modelo.getId() == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione un alumno de la tabla", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (validarCampos()) {
            modelo.setNombre(vista.getTxtNombre().getText());
            modelo.setApellido(vista.getTxtApellido().getText());
            modelo.setEmail(vista.getTxtEmail().getText());
            modelo.setTelefono(vista.getTxtTelefono().getText());
            modelo.setFechaNacimiento(vista.getTxtFechaNacimiento().getText());

            if (modelo.actualizarAlumno()) {
                JOptionPane.showMessageDialog(vista, "Alumno actualizado correctamente");
                limpiarCampos();
                cargarAlumnos();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al actualizar alumno", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void eliminarAlumno() {
        if (modelo.getId() == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione un alumno de la tabla", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Está seguro de eliminar este alumno?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (modelo.eliminarAlumno(modelo.getId())) {
                JOptionPane.showMessageDialog(vista, "Alumno eliminado correctamente");
                limpiarCampos();
                cargarAlumnos();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al eliminar alumno", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

// En AlumnoController.java
    public void cargarAlumnos() {
        List<Alumno> lista = modelo.obtenerAlumnos();
        Object[][] datos = new Object[lista.size()][8];

        for (int i = 0; i < lista.size(); i++) {
            Alumno a = lista.get(i);
            datos[i] = new Object[]{
                a.getId(),
                a.getCodigo(),
                a.getNombre(),
                a.getApellido(),
                a.getEmail(),
                a.getTelefono(),
                a.getFechaNacimiento(),
                a.isEstado() ? "Activo" : "Inactivo"
            };
        }

        vista.actualizarTabla(datos);  // La vista se actualiza sola
    }

    private void seleccionarAlumno() {
        int fila = vista.getTableAlumnos().getSelectedRow();
        if (fila >= 0) {
            modelo.setId(Integer.parseInt(vista.getTableAlumnos().getValueAt(fila, 0).toString()));
            modelo.setCodigo(vista.getTableAlumnos().getValueAt(fila, 1).toString());
            vista.getTxtCodigo().setText(vista.getTableAlumnos().getValueAt(fila, 1).toString());
            vista.getTxtNombre().setText(vista.getTableAlumnos().getValueAt(fila, 2).toString());
            vista.getTxtApellido().setText(vista.getTableAlumnos().getValueAt(fila, 3).toString());
            vista.getTxtEmail().setText(vista.getTableAlumnos().getValueAt(fila, 4) != null ? vista.getTableAlumnos().getValueAt(fila, 4).toString() : "");
            vista.getTxtTelefono().setText(vista.getTableAlumnos().getValueAt(fila, 5) != null ? vista.getTableAlumnos().getValueAt(fila, 5).toString() : "");
            vista.getTxtFechaNacimiento().setText(vista.getTableAlumnos().getValueAt(fila, 6) != null ? vista.getTableAlumnos().getValueAt(fila, 6).toString() : "");
        }
    }

    private void limpiarCampos() {
        modelo.setId(0);
        generarNuevoCodigo();
        vista.getTxtNombre().setText("");
        vista.getTxtApellido().setText("");
        vista.getTxtEmail().setText("");
        vista.getTxtTelefono().setText("");
        vista.getTxtFechaNacimiento().setText("");
        vista.getTableAlumnos().clearSelection();
    }

    private void generarNuevoCodigo() {
        String nuevoCodigo = modelo.generarCodigo();
        vista.getTxtCodigo().setText(nuevoCodigo);
    }

    private boolean validarCampos() {
        if (vista.getTxtNombre().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "El nombre es obligatorio", "Advertencia", JOptionPane.WARNING_MESSAGE);
            vista.getTxtNombre().requestFocus();
            return false;
        }
        if (vista.getTxtApellido().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "El apellido es obligatorio", "Advertencia", JOptionPane.WARNING_MESSAGE);
            vista.getTxtApellido().requestFocus();
            return false;
        }
        return true;
    }
}
