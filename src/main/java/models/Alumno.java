package models;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Alumno {

    private int id;
    private String codigo;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String fechaNacimiento;
    private boolean estado;

    public Alumno() {
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(String fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    // ==================== MÉTODOS CRUD ====================
    public boolean insertarAlumno() {
        String sql = "INSERT INTO alumno (codigo, nombre, apellido, email, telefono, fecha_nacimiento, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, this.codigo);
            ps.setString(2, this.nombre);
            ps.setString(3, this.apellido);
            ps.setString(4, this.email);
            ps.setString(5, this.telefono);
            if (this.fechaNacimiento != null && !this.fechaNacimiento.isEmpty()) {
                ps.setDate(6, java.sql.Date.valueOf(this.fechaNacimiento));
            } else {
                ps.setNull(6, java.sql.Types.DATE);
            }
            ps.setBoolean(7, this.estado);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al insertar alumno: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarAlumno() {
        String sql = "UPDATE alumno SET nombre=?, apellido=?, email=?, telefono=?, fecha_nacimiento=?, estado=? WHERE id_alumno=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, this.nombre);
            ps.setString(2, this.apellido);
            ps.setString(3, this.email);
            ps.setString(4, this.telefono);
            if (this.fechaNacimiento != null && !this.fechaNacimiento.isEmpty()) {
                ps.setDate(5, java.sql.Date.valueOf(this.fechaNacimiento));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }
            ps.setBoolean(6, this.estado);
            ps.setInt(7, this.id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar alumno: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarAlumno(int id) {
        String sql = "DELETE FROM alumno WHERE id_alumno=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar alumno: " + e.getMessage());
            return false;
        }
    }

    public List<Alumno> obtenerAlumnos() {
        List<Alumno> lista = new ArrayList<>();
        String sql = "SELECT * FROM alumno ORDER BY id_alumno";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Alumno alumno = new Alumno();
                alumno.setId(rs.getInt("id_alumno"));
                alumno.setCodigo(rs.getString("codigo"));
                alumno.setNombre(rs.getString("nombre"));
                alumno.setApellido(rs.getString("apellido"));
                alumno.setEmail(rs.getString("email"));
                alumno.setTelefono(rs.getString("telefono"));
                if (rs.getDate("fecha_nacimiento") != null) {
                    alumno.setFechaNacimiento(rs.getDate("fecha_nacimiento").toString());
                }
                alumno.setEstado(rs.getBoolean("estado"));
                lista.add(alumno);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener alumnos: " + e.getMessage());
        }
        return lista;
    }

    public Alumno obtenerAlumnoPorId(int id) {
        Alumno alumno = null;
        String sql = "SELECT * FROM alumno WHERE id_alumno=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                alumno = new Alumno();
                alumno.setId(rs.getInt("id_alumno"));
                alumno.setCodigo(rs.getString("codigo"));
                alumno.setNombre(rs.getString("nombre"));
                alumno.setApellido(rs.getString("apellido"));
                alumno.setEmail(rs.getString("email"));
                alumno.setTelefono(rs.getString("telefono"));
                if (rs.getDate("fecha_nacimiento") != null) {
                    alumno.setFechaNacimiento(rs.getDate("fecha_nacimiento").toString());
                }
                alumno.setEstado(rs.getBoolean("estado"));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener alumno: " + e.getMessage());
        }
        return alumno;
    }

    public Alumno obtenerAlumnoPorCodigo(String codigo) {
        Alumno alumno = null;
        String sql = "SELECT * FROM alumno WHERE codigo=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                alumno = new Alumno();
                alumno.setId(rs.getInt("id_alumno"));
                alumno.setCodigo(rs.getString("codigo"));
                alumno.setNombre(rs.getString("nombre"));
                alumno.setApellido(rs.getString("apellido"));
                alumno.setEmail(rs.getString("email"));
                alumno.setTelefono(rs.getString("telefono"));
                if (rs.getDate("fecha_nacimiento") != null) {
                    alumno.setFechaNacimiento(rs.getDate("fecha_nacimiento").toString());
                }
                alumno.setEstado(rs.getBoolean("estado"));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener alumno: " + e.getMessage());
        }
        return alumno;
    }

    public String generarCodigo() {
        String sql = "SELECT COALESCE(MAX(id_alumno), 0) + 1 AS siguiente FROM alumno";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int siguiente = rs.getInt("siguiente");
                return String.format("ALU-%03d", siguiente);
            }
        } catch (SQLException e) {
            System.out.println("Error al generar código: " + e.getMessage());
        }
        return "ALU-001";
    }
}
