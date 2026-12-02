/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.esquinapp.dao;

import com.esquinapp.config.ConexionBD;
import com.esquinapp.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario autenticar(String usuario, String contrasena) throws SQLException {
        String sql = "SELECT idUsuario, nombre, documento, usuario, contrasena, rol, estado "
                   + "FROM usuario WHERE usuario = ? AND contrasena = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, contrasena);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    public boolean existeUsuarioODocumento(String usuario, String documento) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE usuario = ? OR documento = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeUsuarioODocumentoEditar(String usuario, String documento, int idUsuario) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE (usuario = ? OR documento = ?) AND idUsuario <> ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, documento);
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registrarUsuario(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario (nombre, documento, usuario, contrasena, rol, estado) "
                   + "VALUES (?, ?, ?, ?, ?, 'Activo')";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getDocumento());
            ps.setString(3, u.getUsuario());
            ps.setString(4, u.getContrasena());
            ps.setString(5, u.getRol());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Usuario> listarUsuarios() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUsuario, nombre, documento, usuario, contrasena, rol, estado "
                   + "FROM usuario ORDER BY idUsuario DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        }
        return lista;
    }

    public List<Usuario> listarPorRol(String rol) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUsuario, nombre, documento, usuario, contrasena, rol, estado "
                   + "FROM usuario WHERE rol = ? ORDER BY idUsuario DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rol);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearUsuario(rs));
                }
            }
        }
        return lista;
    }

    public List<Usuario> listarDomiciliariosActivos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUsuario, nombre, documento, usuario, contrasena, rol, estado "
                   + "FROM usuario WHERE rol = 'Domiciliario' AND estado = 'Activo' ORDER BY nombre ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        }
        return lista;
    }

    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT idUsuario, nombre, documento, usuario, contrasena, rol, estado "
                   + "FROM usuario WHERE idUsuario = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    public boolean actualizarUsuario(Usuario u) throws SQLException {
        String sql = "UPDATE usuario SET nombre = ?, documento = ?, usuario = ?, contrasena = ?, rol = ? "
                   + "WHERE idUsuario = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getDocumento());
            ps.setString(3, u.getUsuario());
            ps.setString(4, u.getContrasena());
            ps.setString(5, u.getRol());
            ps.setInt(6, u.getIdUsuario());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(int idUsuario, String nuevoEstado) throws SQLException {
        String sql = "UPDATE usuario SET estado = ? WHERE idUsuario = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("idUsuario"));
        u.setNombre(rs.getString("nombre"));
        u.setDocumento(rs.getString("documento"));
        u.setUsuario(rs.getString("usuario"));
        u.setContrasena(rs.getString("contrasena"));
        u.setRol(rs.getString("rol"));
        u.setEstado(rs.getString("estado"));
        return u;
    }
}