package com.sistema.service;

import com.sistema.db.Banco;
import com.sistema.model.Funcionario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FuncionarioService {

    public Funcionario cadastrar(String tipo, String nome, String documento, String ie,
                                  String matricula, String email, String celular,
                                  boolean celularWpp, String loginUsuario, String loginSenha,
                                  String categoria, String sexo, String status) {
        String sql = "INSERT INTO funcionarios (tipo,nome,documento,ie,matricula,email,celular," +
                     "celular_wpp,login_usuario,login_senha,categoria,sexo,status)" +
                     " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tipo);
            ps.setString(2, nome);
            ps.setString(3, documento);
            ps.setString(4, ie);
            ps.setString(5, matricula);
            ps.setString(6, email);
            ps.setString(7, celular);
            ps.setInt   (8, celularWpp ? 1 : 0);
            ps.setString(9, loginUsuario);
            ps.setString(10, loginSenha);
            ps.setString(11, categoria);
            ps.setString(12, sexo);
            ps.setString(13, status);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int id = keys.next() ? keys.getInt(1) : -1;
            return new Funcionario(id, tipo, nome, documento, ie, matricula, email,
                                   celular, celularWpp, loginUsuario, loginSenha,
                                   categoria, sexo, status);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Funcionario> listarTodos() {
        List<Funcionario> lista = new ArrayList<>();
        try (Connection con = Banco.conectar();
             ResultSet rs = con.createStatement().executeQuery("SELECT * FROM funcionarios ORDER BY id")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return lista;
    }

    public Optional<Funcionario> buscarPorLogin(String usuario, String senha) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM funcionarios WHERE login_usuario=? AND login_senha=? AND status='Ativo'")) {
            ps.setString(1, usuario);
            ps.setString(2, senha);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Funcionario> buscarPorId(int id) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM funcionarios WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Funcionario> buscarPorLoginUsuario(String login) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM funcionarios WHERE login_usuario=? AND status='Ativo'")) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Funcionario> buscarPorLoginOuEmail(String loginOuEmail) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM funcionarios WHERE (login_usuario=? OR email=?) AND status='Ativo' LIMIT 1")) {
            ps.setString(1, loginOuEmail);
            ps.setString(2, loginOuEmail);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void salvarCodigoReset(int id, String codigo, long expiracaoMs) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE funcionarios SET reset_codigo=?, reset_expiracao=? WHERE id=?")) {
            ps.setString(1, codigo);
            ps.setLong(2, expiracaoMs);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean validarCodigo(int id, String codigo) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT reset_codigo, reset_expiracao FROM funcionarios WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return false;
            String codSalvo = rs.getString("reset_codigo");
            long   expiracao = rs.getLong("reset_expiracao");
            return codigo.equals(codSalvo) && System.currentTimeMillis() < expiracao;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean redefinirSenha(int id, String novaSenha) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE funcionarios SET login_senha=?, reset_codigo='', reset_expiracao=0 WHERE id=?")) {
            ps.setString(1, novaSenha);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean atualizar(int id, String tipo, String nome, String documento, String ie,
                              String matricula, String email, String celular,
                              boolean celularWpp, String loginUsuario, String loginSenha,
                              String categoria, String sexo, String status) {
        String sql = "UPDATE funcionarios SET tipo=?,nome=?,documento=?,ie=?,matricula=?,email=?," +
                     "celular=?,celular_wpp=?,login_usuario=?,login_senha=?,categoria=?,sexo=?,status=?" +
                     " WHERE id=?";
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setString(2, nome);
            ps.setString(3, documento);
            ps.setString(4, ie);
            ps.setString(5, matricula);
            ps.setString(6, email);
            ps.setString(7, celular);
            ps.setInt   (8, celularWpp ? 1 : 0);
            ps.setString(9, loginUsuario);
            ps.setString(10, loginSenha);
            ps.setString(11, categoria);
            ps.setString(12, sexo);
            ps.setString(13, status);
            ps.setInt   (14, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean atualizarPerfil(int id, String nome, String email, String celular,
                                    boolean celularWpp, String tipo, String documento,
                                    String ie, String sexo, byte[] foto) {
        String sql = "UPDATE funcionarios SET nome=?,email=?,celular=?,celular_wpp=?," +
                     "tipo=?,documento=?,ie=?,sexo=?,foto=? WHERE id=?";
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome);      ps.setString(2, email);
            ps.setString(3, celular);   ps.setInt(4, celularWpp ? 1 : 0);
            ps.setString(5, tipo);      ps.setString(6, documento);
            ps.setString(7, ie);        ps.setString(8, sexo);
            ps.setBytes(9, foto);       ps.setInt(10, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean trocarSenha(int id, String senhaAtual, String novaSenha) {
        try (Connection con = Banco.conectar()) {
            PreparedStatement check = con.prepareStatement(
                "SELECT login_senha FROM funcionarios WHERE id=?");
            check.setInt(1, id);
            ResultSet rs = check.executeQuery();
            if (!rs.next() || !senhaAtual.equals(rs.getString("login_senha"))) return false;
            PreparedStatement upd = con.prepareStatement(
                "UPDATE funcionarios SET login_senha=? WHERE id=?");
            upd.setString(1, novaSenha);
            upd.setInt(2, id);
            return upd.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Funcionario mapear(ResultSet rs) throws SQLException {
        return new Funcionario(
            rs.getInt("id"),
            rs.getString("tipo"),
            rs.getString("nome"),
            rs.getString("documento"),
            rs.getString("ie"),
            rs.getString("matricula"),
            rs.getString("email"),
            rs.getString("celular"),
            rs.getInt("celular_wpp") == 1,
            rs.getString("login_usuario"),
            rs.getString("login_senha"),
            rs.getString("categoria"),
            rs.getString("sexo"),
            rs.getString("status"),
            rs.getBytes("foto")
        );
    }
}
