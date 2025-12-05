package models;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Inscripcion {

    private int idAlumno;
    private int idMateria;
    private String fechaInscripcion;
    private String estado;
    private double notaFinal;
    
    // Campos adicionales para mostrar en la tabla (JOIN)
    private String nombreAlumno;
    private String nombreMateria;

    public Inscripcion() {
    }

    // ==================== GETTERS Y SETTERS ====================
    public int getIdAlumno() {
        return idAlumno;
    }

    public void setIdAlumno(int idAlumno) {
        this.idAlumno = idAlumno;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(String fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getNotaFinal() {
        return notaFinal;
    }

    public void setNotaFinal(double notaFinal) {
        this.notaFinal = notaFinal;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        this.nombreAlumno = nombreAlumno;
    }

    public String getNombreMateria() {
        return nombreMateria;
    }

    public void setNombreMateria(String nombreMateria) {
        this.nombreMateria = nombreMateria;
    }

    // ==================== MÉTODOS CRUD ====================
    
    public boolean insertarInscripcion() {
        String sql = "INSERT INTO inscripcion (id_alumno, id_materia, fecha_inscripcion, estado, nota_final) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, this.idAlumno);
            ps.setInt(2, this.idMateria);
            if (this.fechaInscripcion != null && !this.fechaInscripcion.isEmpty()) {
                ps.setDate(3, java.sql.Date.valueOf(this.fechaInscripcion));
            } else {
                ps.setDate(3, new java.sql.Date(System.currentTimeMillis()));
            }
            ps.setString(4, this.estado);
            if (this.notaFinal > 0) {
                ps.setDouble(5, this.notaFinal);
            } else {
                ps.setNull(5, java.sql.Types.DECIMAL);
            }
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al insertar inscripción: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarInscripcion() {
        String sql = "UPDATE inscripcion SET fecha_inscripcion=?, estado=?, nota_final=? WHERE id_alumno=? AND id_materia=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            if (this.fechaInscripcion != null && !this.fechaInscripcion.isEmpty()) {
                ps.setDate(1, java.sql.Date.valueOf(this.fechaInscripcion));
            } else {
                ps.setNull(1, java.sql.Types.DATE);
            }
            ps.setString(2, this.estado);
            if (this.notaFinal > 0) {
                ps.setDouble(3, this.notaFinal);
            } else {
                ps.setNull(3, java.sql.Types.DECIMAL);
            }
            ps.setInt(4, this.idAlumno);
            ps.setInt(5, this.idMateria);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar inscripción: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarInscripcion(int idAlumno, int idMateria) {
        String sql = "DELETE FROM inscripcion WHERE id_alumno=? AND id_materia=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idAlumno);
            ps.setInt(2, idMateria);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar inscripción: " + e.getMessage());
            return false;
        }
    }

    public List<Inscripcion> obtenerInscripciones() {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "SELECT i.id_alumno, i.id_materia, i.fecha_inscripcion, i.estado, i.nota_final, " +
                     "CONCAT(a.nombre, ' ', a.apellido) AS nombre_alumno, m.nombre AS nombre_materia " +
                     "FROM inscripcion i " +
                     "JOIN alumno a ON i.id_alumno = a.id_alumno " +
                     "JOIN materia m ON i.id_materia = m.id_materia " +
                     "ORDER BY i.fecha_inscripcion DESC";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Inscripcion insc = new Inscripcion();
                insc.setIdAlumno(rs.getInt("id_alumno"));
                insc.setIdMateria(rs.getInt("id_materia"));
                if (rs.getDate("fecha_inscripcion") != null) {
                    insc.setFechaInscripcion(rs.getDate("fecha_inscripcion").toString());
                }
                insc.setEstado(rs.getString("estado"));
                insc.setNotaFinal(rs.getDouble("nota_final"));
                insc.setNombreAlumno(rs.getString("nombre_alumno"));
                insc.setNombreMateria(rs.getString("nombre_materia"));
                lista.add(insc);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener inscripciones: " + e.getMessage());
        }
        return lista;
    }

    public Inscripcion obtenerInscripcionPorIds(int idAlumno, int idMateria) {
        Inscripcion insc = null;
        String sql = "SELECT i.id_alumno, i.id_materia, i.fecha_inscripcion, i.estado, i.nota_final, " +
                     "CONCAT(a.nombre, ' ', a.apellido) AS nombre_alumno, m.nombre AS nombre_materia " +
                     "FROM inscripcion i " +
                     "JOIN alumno a ON i.id_alumno = a.id_alumno " +
                     "JOIN materia m ON i.id_materia = m.id_materia " +
                     "WHERE i.id_alumno=? AND i.id_materia=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idAlumno);
            ps.setInt(2, idMateria);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                insc = new Inscripcion();
                insc.setIdAlumno(rs.getInt("id_alumno"));
                insc.setIdMateria(rs.getInt("id_materia"));
                if (rs.getDate("fecha_inscripcion") != null) {
                    insc.setFechaInscripcion(rs.getDate("fecha_inscripcion").toString());
                }
                insc.setEstado(rs.getString("estado"));
                insc.setNotaFinal(rs.getDouble("nota_final"));
                insc.setNombreAlumno(rs.getString("nombre_alumno"));
                insc.setNombreMateria(rs.getString("nombre_materia"));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener inscripción: " + e.getMessage());
        }
        return insc;
    }

    // Verificar si ya existe una inscripción
    public boolean existeInscripcion(int idAlumno, int idMateria) {
        String sql = "SELECT COUNT(*) FROM inscripcion WHERE id_alumno=? AND id_materia=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idAlumno);
            ps.setInt(2, idMateria);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar inscripción: " + e.getMessage());
        }
        return false;
    }
}