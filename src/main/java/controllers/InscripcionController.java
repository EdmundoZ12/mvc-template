package controllers;

import models.Inscripcion;
import models.Alumno;
import models.Materia;
import views.InscripcionView;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import views.InscripcionView2;

public class InscripcionController {

    private Inscripcion modelo;
    private Alumno modeloAlumno;
    private Materia modeloMateria;
    private InscripcionView2 vista;
    
    // Maps para guardar la relación entre nombre mostrado e ID
    private Map<String, Integer> mapaAlumnos;
    private Map<String, Integer> mapaMaterias;
    
    // Variables para guardar la selección actual (clave compuesta)
    private int idAlumnoSeleccionado = 0;
    private int idMateriaSeleccionada = 0;

    public InscripcionController() {
        this.modelo = new Inscripcion();
        this.modeloAlumno = new Alumno();
        this.modeloMateria = new Materia();
        this.vista = new InscripcionView2();
        this.mapaAlumnos = new HashMap<>();
        this.mapaMaterias = new HashMap<>();
        
        this.vista.setVisible(true);
        initEvents();
        cargarAlumnos();
        cargarMaterias();
        cargarInscripciones();
        setFechaActual();
    }

    private void initEvents() {
        vista.getBtnInscribir().addActionListener(e -> inscribirAlumno());
        vista.getBtnActualizar().addActionListener(e -> actualizarInscripcion());
        vista.getBtnEliminar().addActionListener(e -> eliminarInscripcion());
        vista.getBtnLimpiar().addActionListener(e -> limpiarCampos());
        vista.getTableInscripciones().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                seleccionarInscripcion();
            }
        });
    }

    // ==================== CARGAR COMBOS ====================
    private void cargarAlumnos() {
        vista.getCmbAlumno().removeAllItems();
        mapaAlumnos.clear();
        
        List<Alumno> lista = modeloAlumno.obtenerAlumnos();
        for (Alumno a : lista) {
            String nombreCompleto = a.getCodigo() + " - " + a.getNombre() + " " + a.getApellido();
            vista.getCmbAlumno().addItem(nombreCompleto);
            mapaAlumnos.put(nombreCompleto, a.getId());
        }
    }

    private void cargarMaterias() {
        vista.getCmbMateria().removeAllItems();
        mapaMaterias.clear();
        
        List<Materia> lista = modeloMateria.obtenerMaterias();
        for (Materia m : lista) {
            String nombreMateria = m.getCodigo() + " - " + m.getNombre();
            vista.getCmbMateria().addItem(nombreMateria);
            mapaMaterias.put(nombreMateria, m.getId());
        }
    }

    // ==================== CRUD INSCRIPCIONES ====================
    public void inscribirAlumno() {
        if (!validarCampos()) return;
        
        String alumnoSeleccionado = (String) vista.getCmbAlumno().getSelectedItem();
        String materiaSeleccionada = (String) vista.getCmbMateria().getSelectedItem();
        
        int idAlumno = mapaAlumnos.get(alumnoSeleccionado);
        int idMateria = mapaMaterias.get(materiaSeleccionada);
        
        // Verificar si ya existe
        if (modelo.existeInscripcion(idAlumno, idMateria)) {
            JOptionPane.showMessageDialog(vista, 
                "Este alumno ya está inscrito en esta materia", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        modelo.setIdAlumno(idAlumno);
        modelo.setIdMateria(idMateria);
        modelo.setFechaInscripcion(vista.getTxtFecha().getText());
        modelo.setEstado((String) vista.getCmbEstado().getSelectedItem());
        
        String notaStr = vista.getTxtNotaFinal().getText().trim();
        if (!notaStr.isEmpty()) {
            try {
                modelo.setNotaFinal(Double.parseDouble(notaStr));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(vista, "La nota debe ser un número válido", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            modelo.setNotaFinal(0);
        }
        
        if (modelo.insertarInscripcion()) {
            JOptionPane.showMessageDialog(vista, "Alumno inscrito correctamente");
            limpiarCampos();
            cargarInscripciones();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al inscribir alumno", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void actualizarInscripcion() {
        if (idAlumnoSeleccionado == 0 || idMateriaSeleccionada == 0) {
            JOptionPane.showMessageDialog(vista, 
                "Seleccione una inscripción de la tabla", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        modelo.setIdAlumno(idAlumnoSeleccionado);
        modelo.setIdMateria(idMateriaSeleccionada);
        modelo.setFechaInscripcion(vista.getTxtFecha().getText());
        modelo.setEstado((String) vista.getCmbEstado().getSelectedItem());
        
        String notaStr = vista.getTxtNotaFinal().getText().trim();
        if (!notaStr.isEmpty()) {
            try {
                modelo.setNotaFinal(Double.parseDouble(notaStr));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(vista, "La nota debe ser un número válido", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            modelo.setNotaFinal(0);
        }
        
        if (modelo.actualizarInscripcion()) {
            JOptionPane.showMessageDialog(vista, "Inscripción actualizada correctamente");
            limpiarCampos();
            cargarInscripciones();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al actualizar inscripción", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void eliminarInscripcion() {
        if (idAlumnoSeleccionado == 0 || idMateriaSeleccionada == 0) {
            JOptionPane.showMessageDialog(vista, 
                "Seleccione una inscripción de la tabla", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(vista, 
            "¿Está seguro de eliminar esta inscripción?", 
            "Confirmar", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            if (modelo.eliminarInscripcion(idAlumnoSeleccionado, idMateriaSeleccionada)) {
                JOptionPane.showMessageDialog(vista, "Inscripción eliminada correctamente");
                limpiarCampos();
                cargarInscripciones();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al eliminar inscripción", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void cargarInscripciones() {
        List<Inscripcion> lista = modelo.obtenerInscripciones();
        Object[][] datos = new Object[lista.size()][7];
        
        for (int i = 0; i < lista.size(); i++) {
            Inscripcion insc = lista.get(i);
            datos[i] = new Object[]{
                insc.getIdAlumno(),
                insc.getIdMateria(),
                insc.getNombreAlumno(),
                insc.getNombreMateria(),
                insc.getFechaInscripcion(),
                insc.getEstado(),
                insc.getNotaFinal() > 0 ? insc.getNotaFinal() : ""
            };
        }
        
        vista.actualizarTabla(datos);
    }

    // ==================== MÉTODOS AUXILIARES ====================
    private void seleccionarInscripcion() {
        int fila = vista.getTableInscripciones().getSelectedRow();
        if (fila >= 0) {
            idAlumnoSeleccionado = Integer.parseInt(
                vista.getTableInscripciones().getValueAt(fila, 0).toString());
            idMateriaSeleccionada = Integer.parseInt(
                vista.getTableInscripciones().getValueAt(fila, 1).toString());
            
            // Buscar y seleccionar en combos
            String nombreAlumno = vista.getTableInscripciones().getValueAt(fila, 2).toString();
            String nombreMateria = vista.getTableInscripciones().getValueAt(fila, 3).toString();
            
            // Seleccionar en combo Alumno
            for (int i = 0; i < vista.getCmbAlumno().getItemCount(); i++) {
                if (vista.getCmbAlumno().getItemAt(i).contains(nombreAlumno.split(" ")[0])) {
                    vista.getCmbAlumno().setSelectedIndex(i);
                    break;
                }
            }
            
            // Seleccionar en combo Materia
            for (int i = 0; i < vista.getCmbMateria().getItemCount(); i++) {
                if (vista.getCmbMateria().getItemAt(i).contains(nombreMateria)) {
                    vista.getCmbMateria().setSelectedIndex(i);
                    break;
                }
            }
            
            // Cargar otros campos
            Object fecha = vista.getTableInscripciones().getValueAt(fila, 4);
            vista.getTxtFecha().setText(fecha != null ? fecha.toString() : "");
            
            String estado = vista.getTableInscripciones().getValueAt(fila, 5).toString();
            vista.getCmbEstado().setSelectedItem(estado);
            
            Object nota = vista.getTableInscripciones().getValueAt(fila, 6);
            vista.getTxtNotaFinal().setText(nota != null && !nota.toString().isEmpty() ? nota.toString() : "");
            
            // Deshabilitar combos cuando se está editando
            vista.getCmbAlumno().setEnabled(false);
            vista.getCmbMateria().setEnabled(false);
        }
    }

    private void limpiarCampos() {
        idAlumnoSeleccionado = 0;
        idMateriaSeleccionada = 0;
        vista.getCmbAlumno().setSelectedIndex(0);
        vista.getCmbMateria().setSelectedIndex(0);
        setFechaActual();
        vista.getCmbEstado().setSelectedIndex(0);
        vista.getTxtNotaFinal().setText("");
        vista.getTableInscripciones().clearSelection();
        
        // Habilitar combos nuevamente
        vista.getCmbAlumno().setEnabled(true);
        vista.getCmbMateria().setEnabled(true);
    }

    private void setFechaActual() {
        java.time.LocalDate hoy = java.time.LocalDate.now();
        vista.getTxtFecha().setText(hoy.toString());
    }

    private boolean validarCampos() {
        if (vista.getCmbAlumno().getSelectedItem() == null) {
            JOptionPane.showMessageDialog(vista, "Seleccione un alumno", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (vista.getCmbMateria().getSelectedItem() == null) {
            JOptionPane.showMessageDialog(vista, "Seleccione una materia", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}