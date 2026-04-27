package com.sistema.service;

import com.sistema.db.Banco;
import com.sistema.model.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteService {

    public Cliente cadastrar(String tipo, String nome, String documento, String ie,
                              String email, String telFixo, boolean telFixoWpp,
                              String celular, boolean celularWpp,
                              String status, String observacao) {
        String sql = "INSERT INTO clientes (tipo,nome,documento,ie,email,tel_fixo,tel_fixo_wpp," +
                     "celular,celular_wpp,status,observacao) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tipo);
            ps.setString(2, nome);
            ps.setString(3, documento);
            ps.setString(4, ie);
            ps.setString(5, email);
            ps.setString(6, telFixo);
            ps.setInt   (7, telFixoWpp ? 1 : 0);
            ps.setString(8, celular);
            ps.setInt   (9, celularWpp ? 1 : 0);
            ps.setString(10, status);
            ps.setString(11, observacao);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int id = keys.next() ? keys.getInt(1) : -1;
            return new Cliente(id, tipo, nome, documento, ie, email,
                               telFixo, telFixoWpp, celular, celularWpp, status, observacao);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = Banco.conectar();
             ResultSet rs = con.createStatement().executeQuery("SELECT * FROM clientes ORDER BY id")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return lista;
    }

    public Optional<Cliente> buscarPorId(int id) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean atualizar(int id, String tipo, String nome, String documento, String ie,
                              String email, String telFixo, boolean telFixoWpp,
                              String celular, boolean celularWpp,
                              String status, String observacao) {
        String sql = "UPDATE clientes SET tipo=?,nome=?,documento=?,ie=?,email=?,tel_fixo=?," +
                     "tel_fixo_wpp=?,celular=?,celular_wpp=?,status=?,observacao=? WHERE id=?";
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setString(2, nome);
            ps.setString(3, documento);
            ps.setString(4, ie);
            ps.setString(5, email);
            ps.setString(6, telFixo);
            ps.setInt   (7, telFixoWpp ? 1 : 0);
            ps.setString(8, celular);
            ps.setInt   (9, celularWpp ? 1 : 0);
            ps.setString(10, status);
            ps.setString(11, observacao);
            ps.setInt   (12, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean excluir(int id) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
            rs.getInt("id"),
            rs.getString("tipo"),
            rs.getString("nome"),
            rs.getString("documento"),
            rs.getString("ie"),
            rs.getString("email"),
            rs.getString("tel_fixo"),
            rs.getInt("tel_fixo_wpp") == 1,
            rs.getString("celular"),
            rs.getInt("celular_wpp") == 1,
            rs.getString("status"),
            rs.getString("observacao")
        );
    }
}
