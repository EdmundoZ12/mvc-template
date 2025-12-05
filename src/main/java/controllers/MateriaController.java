package controllers;

import models.Materia;
import models.Horario;
import views.MateriaView;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class MateriaController {

    private Materia modelo;
    private Horario modeloHorario;
    private MateriaView vista;
    private List<Horario> horariosTemporales; // Lista temporal antes de guardar

    public MateriaController() {
        this.modelo = new Materia();
        this.modeloHorario = new Horario();
        this.vista = new MateriaView();
        this.horariosTemporales = new ArrayList<>();
        this.vista.setVisible(true);
        initEvents();
        cargarMaterias();
        generarNuevoCodigo();
    }

    private void initEvents() {
        vista.getBtnAgregar().addActionListener(e -> agregarMateria());
        vista.getBtnActualizar().addActionListener(e -> actualizarMateria());
        vista.getBtnEliminar().addActionListener(e -> eliminarMateria());
        vista.getBtnLimpiar().addActionListener(e -> limpiarCampos());
        vista.getBtnAgregarHorario().addActionListener(e -> agregarHorarioTemporal());
        vista.getBtnQuitarHorario().addActionListener(e -> quitarHorarioTemporal());
        vista.getTableMaterias().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                seleccionarMateria();
            }
        });
    }

    public void agregarMateria() {
        if (validarCampos()) {
            modelo.setCodigo(vista.getTxtCodigo().getText());
            modelo.setNombre(vista.getTxtNombre().getText());
            modelo.setDescripcion(vista.getTxtDescripcion().getText());
            modelo.setCreditos(Integer.parseInt(vista.getTxtCreditos().getText()));
            modelo.setEstado(true);

            // Insertar materia y obtener ID generado
            int idMateria = modelo.insertarMateria();

            if (idMateria > 0) {
                // Insertar horarios asociados
                for (Horario h : horariosTemporales) {
                    h.setIdMateria(idMateria);
                    h.insertarHorario();
                }

                JOptionPane.showMessageDialog(vista, "Materia agregada correctamente");
                limpiarCampos();
                cargarMaterias();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al agregar materia", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void actualizarMateria() {
        if (modelo.getId() == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione una materia de la tabla", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (validarCampos()) {
            modelo.setNombre(vista.getTxtNombre().getText());
            modelo.setDescripcion(vista.getTxtDescripcion().getText());
            modelo.setCreditos(Integer.parseInt(vista.getTxtCreditos().getText()));

            if (modelo.actualizarMateria()) {
                JOptionPane.showMessageDialog(vista, "Materia actualizada correctamente");
                limpiarCampos();
                cargarMaterias();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al actualizar materia", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void eliminarMateria() {
        if (modelo.getId() == 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione una materia de la tabla", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(vista,
                "¿Está seguro de eliminar esta materia?\nSe eliminarán también todos sus horarios.",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (modelo.eliminarMateria(modelo.getId())) {
                JOptionPane.showMessageDialog(vista, "Materia eliminada correctamente");
                limpiarCampos();
                cargarMaterias();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al eliminar materia", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void agregarHorarioTemporal() {
        if (validarCamposHorario()) {
            Horario horario = new Horario();
            horario.setDiaSemana(vista.getCmbDiaSemana().getSelectedItem().toString());
            horario.setHoraInicio(vista.getTxtHoraInicio().getText());
            horario.setHoraFin(vista.getTxtHoraFin().getText());
            horario.setAula(vista.getTxtAula().getText());

            // Si estamos editando una materia existente, guardar directamente en BD
            if (modelo.getId() > 0) {
                horario.setIdMateria(modelo.getId());
                if (horario.insertarHorario()) {
                    cargarHorarios(modelo.getId());
                }
            } else {
                // Si es nueva materia, agregar a lista temporal
                horariosTemporales.add(horario);
                actualizarTablaHorariosTemporales();
            }

            limpiarCamposHorario();
        }
    }

    public void quitarHorarioTemporal() {
        int fila = vista.getTableHorarios().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista, "Seleccione un horario de la tabla", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Si estamos editando una materia existente, eliminar de BD
        if (modelo.getId() > 0) {
            List<Horario> horarios = modeloHorario.obtenerHorariosPorMateria(modelo.getId());
            if (fila < horarios.size()) {
                int idHorario = horarios.get(fila).getId();
                if (modeloHorario.eliminarHorario(idHorario)) {
                    cargarHorarios(modelo.getId());
                }
            }
        } else {
            // Si es nueva materia, quitar de lista temporal
            if (fila < horariosTemporales.size()) {
                horariosTemporales.remove(fila);
                actualizarTablaHorariosTemporales();
            }
        }
    }

    public void cargarMaterias() {
        List<Materia> lista = modelo.obtenerMaterias();
        Object[][] datos = new Object[lista.size()][6];

        for (int i = 0; i < lista.size(); i++) {
            Materia m = lista.get(i);
            datos[i] = new Object[]{
                m.getId(),
                m.getCodigo(),
                m.getNombre(),
                m.getDescripcion(),
                m.getCreditos(),
                m.isEstado() ? "Activo" : "Inactivo"
            };
        }

        vista.actualizarTablaMaterias(datos);
    }

    public void cargarHorarios(int idMateria) {
        List<Horario> lista = modeloHorario.obtenerHorariosPorMateria(idMateria);
        Object[][] datos = new Object[lista.size()][4];

        for (int i = 0; i < lista.size(); i++) {
            Horario h = lista.get(i);
            datos[i] = new Object[]{
                h.getDiaSemana(),
                h.getHoraInicio(),
                h.getHoraFin(),
                h.getAula()
            };
        }

        vista.actualizarTablaHorarios(datos);
    }

    private void actualizarTablaHorariosTemporales() {
        Object[][] datos = new Object[horariosTemporales.size()][4];

        for (int i = 0; i < horariosTemporales.size(); i++) {
            Horario h = horariosTemporales.get(i);
            datos[i] = new Object[]{
                h.getDiaSemana(),
                h.getHoraInicio(),
                h.getHoraFin(),
                h.getAula()
            };
        }

        vista.actualizarTablaHorarios(datos);
    }

    private void seleccionarMateria() {
        int fila = vista.getTableMaterias().getSelectedRow();
        if (fila >= 0) {
            modelo.setId(Integer.parseInt(vista.getTableMaterias().getValueAt(fila, 0).toString()));
            modelo.setCodigo(vista.getTableMaterias().getValueAt(fila, 1).toString());
            vista.getTxtCodigo().setText(vista.getTableMaterias().getValueAt(fila, 1).toString());
            vista.getTxtNombre().setText(vista.getTableMaterias().getValueAt(fila, 2).toString());
            vista.getTxtDescripcion().setText(vista.getTableMaterias().getValueAt(fila, 3) != null ? vista.getTableMaterias().getValueAt(fila, 3).toString() : "");
            vista.getTxtCreditos().setText(vista.getTableMaterias().getValueAt(fila, 4).toString());

            // Cargar horarios de la materia seleccionada
            cargarHorarios(modelo.getId());
            horariosTemporales.clear();
        }
    }

    private void limpiarCampos() {
        modelo.setId(0);
        generarNuevoCodigo();
        vista.getTxtNombre().setText("");
        vista.getTxtDescripcion().setText("");
        vista.getTxtCreditos().setText("");
        vista.getTableMaterias().clearSelection();
        horariosTemporales.clear();
        vista.actualizarTablaHorarios(new Object[0][4]);
        limpiarCamposHorario();
    }

    private void limpiarCamposHorario() {
        vista.getCmbDiaSemana().setSelectedIndex(0);
        vista.getTxtHoraInicio().setText("");
        vista.getTxtHoraFin().setText("");
        vista.getTxtAula().setText("");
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
        if (vista.getTxtCreditos().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Los créditos son obligatorios", "Advertencia", JOptionPane.WARNING_MESSAGE);
            vista.getTxtCreditos().requestFocus();
            return false;
        }
        try {
            int creditos = Integer.parseInt(vista.getTxtCreditos().getText().trim());
            if (creditos <= 0) {
                JOptionPane.showMessageDialog(vista, "Los créditos deben ser mayor a 0", "Advertencia", JOptionPane.WARNING_MESSAGE);
                vista.getTxtCreditos().requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vista, "Los créditos deben ser un número válido", "Advertencia", JOptionPane.WARNING_MESSAGE);
            vista.getTxtCreditos().requestFocus();
            return false;
        }
        return true;
    }

    private boolean validarCamposHorario() {
        if (vista.getTxtHoraInicio().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "La hora de inicio es obligatoria", "Advertencia", JOptionPane.WARNING_MESSAGE);
            vista.getTxtHoraInicio().requestFocus();
            return false;
        }
        if (vista.getTxtHoraFin().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "La hora de fin es obligatoria", "Advertencia", JOptionPane.WARNING_MESSAGE);
            vista.getTxtHoraFin().requestFocus();
            return false;
        }
        if (vista.getTxtAula().getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "El aula es obligatoria", "Advertencia", JOptionPane.WARNING_MESSAGE);
            vista.getTxtAula().requestFocus();
            return false;
        }
        return true;
    }
}
