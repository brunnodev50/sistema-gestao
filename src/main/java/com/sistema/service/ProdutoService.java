package com.sistema.service;

import com.sistema.db.Banco;
import com.sistema.model.Produto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdutoService {

    public Produto cadastrar(String codigo, String nome, String descricao, String categoria,
                              String unidade, double precoCusto, double precoVenda,
                              double estoqueAtual, double estoqueMinimo, String status,
                              byte[] imagem) {
        String sql = "INSERT INTO produtos (codigo,nome,descricao,categoria,unidade," +
                     "preco_custo,preco_venda,estoque_atual,estoque_minimo,status,imagem)" +
                     " VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, codigo);    ps.setString(2, nome);
            ps.setString(3, descricao); ps.setString(4, categoria);
            ps.setString(5, unidade);   ps.setDouble(6, precoCusto);
            ps.setDouble(7, precoVenda);ps.setDouble(8, estoqueAtual);
            ps.setDouble(9, estoqueMinimo); ps.setString(10, status);
            ps.setBytes(11, imagem);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int id = keys.next() ? keys.getInt(1) : -1;
            return new Produto(id, codigo, nome, descricao, categoria, unidade,
                               precoCusto, precoVenda, estoqueAtual, estoqueMinimo, status, imagem);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Produto> listarTodos() {
        return listar("SELECT * FROM produtos ORDER BY nome");
    }

    public List<Produto> listarAtivos() {
        return listar("SELECT * FROM produtos WHERE status='Ativo' ORDER BY nome");
    }

    public List<Produto> listarAbaixoDoMinimo() {
        return listar("SELECT * FROM produtos WHERE estoque_atual <= estoque_minimo ORDER BY nome");
    }

    public int contarAbaixoDoMinimo() {
        try (Connection con = Banco.conectar();
             Statement  st  = con.createStatement();
             ResultSet  rs  = st.executeQuery(
                     "SELECT COUNT(*) FROM produtos WHERE estoque_atual <= estoque_minimo AND status='Ativo'")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private List<Produto> listar(String sql) {
        List<Produto> lista = new ArrayList<>();
        try (Connection con = Banco.conectar();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return lista;
    }

    public Optional<Produto> buscarPorId(int id) {
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM produtos WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean atualizar(int id, String codigo, String nome, String descricao, String categoria,
                              String unidade, double precoCusto, double precoVenda,
                              double estoqueAtual, double estoqueMinimo, String status,
                              byte[] imagem) {
        String sql = "UPDATE produtos SET codigo=?,nome=?,descricao=?,categoria=?,unidade=?," +
                     "preco_custo=?,preco_venda=?,estoque_atual=?,estoque_minimo=?,status=?,imagem=? WHERE id=?";
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);    ps.setString(2, nome);
            ps.setString(3, descricao); ps.setString(4, categoria);
            ps.setString(5, unidade);   ps.setDouble(6, precoCusto);
            ps.setDouble(7, precoVenda);ps.setDouble(8, estoqueAtual);
            ps.setDouble(9, estoqueMinimo); ps.setString(10, status);
            ps.setBytes(11, imagem);    ps.setInt(12, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(rs.getInt("id"), rs.getString("codigo"), rs.getString("nome"),
                rs.getString("descricao"), rs.getString("categoria"), rs.getString("unidade"),
                rs.getDouble("preco_custo"), rs.getDouble("preco_venda"),
                rs.getDouble("estoque_atual"), rs.getDouble("estoque_minimo"),
                rs.getString("status"), rs.getBytes("imagem"));
    }
}
