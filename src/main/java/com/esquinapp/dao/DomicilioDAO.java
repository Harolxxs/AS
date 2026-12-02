/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.dao;

import com.esquinapp.config.ConexionBD;
import com.esquinapp.modelo.Domicilio;
import com.esquinapp.modelo.Pedido;
import com.esquinapp.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class DomicilioDAO {

    public List<Pedido> listarPedidosDisponibles() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.idPedido, p.fecha, p.hora, p.estado, p.observaciones "
                   + "FROM pedido p "
                   + "LEFT JOIN domicilio d ON p.idPedido = d.idPedido "
                   + "WHERE d.idDomicilio IS NULL "
                   + "ORDER BY p.idPedido DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pedido p = new Pedido();
                p.setIdPedido(rs.getInt("idPedido"));
                if (rs.getDate("fecha") != null) {
                    p.setFecha(rs.getDate("fecha").toLocalDate());
                }
                if (rs.getTime("hora") != null) {
                    p.setHora(rs.getTime("hora").toLocalTime());
                }
                p.setEstado(rs.getString("estado"));
                p.setObservaciones(rs.getString("observaciones"));
                lista.add(p);
            }
        }
        return lista;
    }

    public List<Usuario> listarDomiciliariosActivos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUsuario, nombre, rol, estado FROM usuario "
                   + "WHERE rol = 'Domiciliario' AND estado = 'Activo' ORDER BY nombre ASC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNombre(rs.getString("nombre"));
                u.setRol(rs.getString("rol"));
                u.setEstado(rs.getString("estado"));
                lista.add(u);
            }
        }
        return lista;
    }

    public boolean existePedido(int idPedido) throws SQLException {
        String sql = "SELECT 1 FROM pedido WHERE idPedido = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeDomicilioPorPedido(int idPedido) throws SQLException {
        String sql = "SELECT 1 FROM domicilio WHERE idPedido = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registrarDomicilio(Domicilio d) throws SQLException {
        String sql = "INSERT INTO domicilio (idPedido, cliente, telefono, direccion, referencia, formaPago, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?, 'Pendiente')";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getIdPedido());
            ps.setString(2, d.getCliente());
            ps.setString(3, d.getTelefono());
            ps.setString(4, d.getDireccion());
            ps.setString(5, d.getReferencia());
            ps.setString(6, d.getFormaPago());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean asignarDomiciliario(int idDomicilio, int idDomiciliario) throws SQLException {
        String sqlVal = "SELECT 1 FROM usuario WHERE idUsuario = ? AND rol = 'Domiciliario' AND estado = 'Activo'";
        String sqlUpd = "UPDATE domicilio SET idDomiciliario = ? WHERE idDomicilio = ? AND estado = 'Pendiente'";
        try (Connection con = ConexionBD.conectar()) {
            try (PreparedStatement psVal = con.prepareStatement(sqlVal)) {
                psVal.setInt(1, idDomiciliario);
                try (ResultSet rs = psVal.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                }
            }
            try (PreparedStatement psUpd = con.prepareStatement(sqlUpd)) {
                psUpd.setInt(1, idDomiciliario);
                psUpd.setInt(2, idDomicilio);
                return psUpd.executeUpdate() > 0;
            }
        }
    }

    public boolean despacharDomicilio(int idDomicilio) throws SQLException {
        String sql = "UPDATE domicilio SET estado = 'Despachado', horaSalida = NOW() "
                   + "WHERE idDomicilio = ? AND estado = 'Pendiente' AND idDomiciliario IS NOT NULL";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDomicilio);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean entregarDomicilio(int idDomicilio) throws SQLException {
        String sql = "UPDATE domicilio SET estado = 'Entregado', horaEntrega = NOW() "
                   + "WHERE idDomicilio = ? AND estado = 'Despachado'";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDomicilio);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Domicilio> listarActivos() throws SQLException {
        String sql = "SELECT d.*, u.nombre AS nombreDomiciliario "
                   + "FROM domicilio d "
                   + "LEFT JOIN usuario u ON d.idDomiciliario = u.idUsuario "
                   + "WHERE d.estado IN ('Pendiente', 'Despachado') "
                   + "ORDER BY d.idDomicilio DESC";
        return ejecutarConsultaLista(sql, null);
    }

    public List<Domicilio> listarPorDomiciliario(int idDomiciliario) throws SQLException {
        String sql = "SELECT d.*, u.nombre AS nombreDomiciliario "
                   + "FROM domicilio d "
                   + "LEFT JOIN usuario u ON d.idDomiciliario = u.idUsuario "
                   + "WHERE d.idDomiciliario = ? AND d.estado <> 'Entregado' "
                   + "ORDER BY d.idDomicilio DESC";
        return ejecutarConsultaLista(sql, idDomiciliario);
    }

    public List<Domicilio> listarEntregados() throws SQLException {
        String sql = "SELECT d.*, u.nombre AS nombreDomiciliario "
                   + "FROM domicilio d "
                   + "LEFT JOIN usuario u ON d.idDomiciliario = u.idUsuario "
                   + "WHERE d.estado = 'Entregado' "
                   + "ORDER BY d.horaEntrega DESC, d.idDomicilio DESC";
        return ejecutarConsultaLista(sql, null);
    }

    public Domicilio buscarPorId(int idDomicilio) throws SQLException {
        String sql = "SELECT d.*, u.nombre AS nombreDomiciliario "
                   + "FROM domicilio d "
                   + "LEFT JOIN usuario u ON d.idDomiciliario = u.idUsuario "
                   + "WHERE d.idDomicilio = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDomicilio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDomicilio(rs);
                }
            }
        }
        return null;
    }

    private List<Domicilio> ejecutarConsultaLista(String sql, Integer paramInt) throws SQLException {
        List<Domicilio> lista = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (paramInt != null) {
                ps.setInt(1, paramInt);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDomicilio(rs));
                }
            }
        }
        return lista;
    }

    private Domicilio mapearDomicilio(ResultSet rs) throws SQLException {
        Domicilio d = new Domicilio();
        d.setIdDomicilio(rs.getInt("idDomicilio"));
        d.setIdPedido(rs.getInt("idPedido"));
        int idDom = rs.getInt("idDomiciliario");
        d.setIdDomiciliario(rs.wasNull() ? null : idDom);
        d.setNombreDomiciliario(rs.getString("nombreDomiciliario"));
        d.setCliente(rs.getString("cliente"));
        d.setTelefono(rs.getString("telefono"));
        d.setDireccion(rs.getString("direccion"));
        d.setReferencia(rs.getString("referencia"));
        d.setFormaPago(rs.getString("formaPago"));
        d.setEstado(rs.getString("estado"));
        Timestamp tsSalida = rs.getTimestamp("horaSalida");
        if (tsSalida != null) {
            d.setHoraSalida(tsSalida.toLocalDateTime());
        }
        Timestamp tsEntrega = rs.getTimestamp("horaEntrega");
        if (tsEntrega != null) {
            d.setHoraEntrega(tsEntrega.toLocalDateTime());
        }
        return d;
    }
}