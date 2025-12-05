package models;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Horario {

    private int id;
    private int idMateria;
    private String diaSemana;
    private String horaInicio;
    private String horaFin;
    private String aula;

    public Horario() {
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public String getAula() {
        return aula;
    }

    public void setAula(String aula) {
        this.aula = aula;
    }

    // ==================== MÉTODOS CRUD ====================
    public boolean insertarHorario() {
        String sql = "INSERT INTO horario (id_materia, dia_semana, hora_inicio, hora_fin, aula) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, this.idMateria);
            ps.setString(2, this.diaSemana);
            ps.setTime(3, java.sql.Time.valueOf(this.horaInicio + ":00"));
            ps.setTime(4, java.sql.Time.valueOf(this.horaFin + ":00"));
            ps.setString(5, this.aula);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al insertar horario: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarHorario(int id) {
        String sql = "DELETE FROM horario WHERE id_horario=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar horario: " + e.getMessage());
            return false;
        }
    }

    public List<Horario> obtenerHorariosPorMateria(int idMateria) {
        List<Horario> lista = new ArrayList<>();
        String sql = "SELECT * FROM horario WHERE id_materia=? ORDER BY id_horario";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idMateria);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Horario horario = new Horario();
                horario.setId(rs.getInt("id_horario"));
                horario.setIdMateria(rs.getInt("id_materia"));
                horario.setDiaSemana(rs.getString("dia_semana"));
                horario.setHoraInicio(rs.getTime("hora_inicio").toString().substring(0, 5));
                horario.setHoraFin(rs.getTime("hora_fin").toString().substring(0, 5));
                horario.setAula(rs.getString("aula"));
                lista.add(horario);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener horarios: " + e.getMessage());
        }
        return lista;
    }
}
