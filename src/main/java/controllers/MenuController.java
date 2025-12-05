package controllers;

import views.MenuPrincipal;
import javax.swing.JOptionPane;

public class MenuController {

    private MenuPrincipal vista;

    public MenuController() {
        this.vista = new MenuPrincipal();
        this.vista.setVisible(true);
        initEvents();
    }

    private void initEvents() {
        vista.getBtnGestionarAlumnos().addActionListener(e -> abrirGestionAlumnos());
        vista.getBtnGestionarMaterias().addActionListener(e -> abrirGestionMaterias());
        vista.getBtnInscribirAlumno().addActionListener(e -> abrirInscripcion());
        vista.getBtnSalir().addActionListener(e -> salir());
    }

    private void abrirGestionAlumnos() {
        new AlumnoController();
    }

    private void abrirGestionMaterias() {
        new MateriaController();
    }

    private void abrirInscripcion() {
        JOptionPane.showMessageDialog(vista, "Módulo en desarrollo");
    }

    private void salir() {
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Está seguro de salir?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
