package models;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Materia {

    private int id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int creditos;
    private boolean estado;

    public Materia() {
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    // ==================== MÉTODOS CRUD ====================
    public int insertarMateria() {
        String sql = "INSERT INTO materia (codigo, nombre, descripcion, creditos, estado) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, this.codigo);
            ps.setString(2, this.nombre);
            ps.setString(3, this.descripcion);
            ps.setInt(4, this.creditos);
            ps.setBoolean(5, this.estado);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar materia: " + e.getMessage());
        }
        return -1;
    }

    public boolean actualizarMateria() {
        String sql = "UPDATE materia SET nombre=?, descripcion=?, creditos=?, estado=? WHERE id_materia=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, this.nombre);
            ps.setString(2, this.descripcion);
            ps.setInt(3, this.creditos);
            ps.setBoolean(4, this.estado);
            ps.setInt(5, this.id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar materia: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarMateria(int id) {
        String sql = "DELETE FROM materia WHERE id_materia=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar materia: " + e.getMessage());
            return false;
        }
    }

    public List<Materia> obtenerMaterias() {
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT * FROM materia ORDER BY id_materia";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Materia materia = new Materia();
                materia.setId(rs.getInt("id_materia"));
                materia.setCodigo(rs.getString("codigo"));
                materia.setNombre(rs.getString("nombre"));
                materia.setDescripcion(rs.getString("descripcion"));
                materia.setCreditos(rs.getInt("creditos"));
                materia.setEstado(rs.getBoolean("estado"));
                lista.add(materia);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener materias: " + e.getMessage());
        }
        return lista;
    }

    public Materia obtenerMateriaPorId(int id) {
        Materia materia = null;
        String sql = "SELECT * FROM materia WHERE id_materia=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                materia = new Materia();
                materia.setId(rs.getInt("id_materia"));
                materia.setCodigo(rs.getString("codigo"));
                materia.setNombre(rs.getString("nombre"));
                materia.setDescripcion(rs.getString("descripcion"));
                materia.setCreditos(rs.getInt("creditos"));
                materia.setEstado(rs.getBoolean("estado"));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener materia: " + e.getMessage());
        }
        return materia;
    }

    public String generarCodigo() {
        String sql = "SELECT COALESCE(MAX(id_materia), 0) + 1 AS siguiente FROM materia";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int siguiente = rs.getInt("siguiente");
                return String.format("MAT-%03d", siguiente);
            }
        } catch (SQLException e) {
            System.out.println("Error al generar código: " + e.getMessage());
        }
        return "MAT-001";
    }
}
