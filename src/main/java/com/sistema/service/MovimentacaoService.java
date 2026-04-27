package com.sistema.service;

import com.sistema.SessaoAtual;
import com.sistema.db.Banco;
import com.sistema.model.MovimentacaoEstoque;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void registrar(int produtoId, String produtoNome, String tipo,
                          double quantidade, String motivo, String observacao) {
        try (Connection con = Banco.conectar()) {
            con.setAutoCommit(false);
            try {
                PreparedStatement psM = con.prepareStatement(
                        "INSERT INTO movimentacoes_estoque " +
                        "(data,produto_id,produto_nome,tipo,quantidade,motivo,operador,observacao) " +
                        "VALUES (?,?,?,?,?,?,?,?)");
                psM.setString(1, LocalDateTime.now().format(FMT));
                psM.setInt(2, produtoId);     psM.setString(3, produtoNome);
                psM.setString(4, tipo);       psM.setDouble(5, quantidade);
                psM.setString(6, motivo);     psM.setString(7, SessaoAtual.nome);
                psM.setString(8, observacao);
                psM.executeUpdate();

                String sinal = "Entrada".equals(tipo) ? "+" : "-";
                PreparedStatement psE = con.prepareStatement(
                        "UPDATE produtos SET estoque_atual = estoque_atual " + sinal + " ? WHERE id = ?");
                psE.setDouble(1, quantidade);
                psE.setInt(2, produtoId);
                psE.executeUpdate();

                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw new RuntimeException(e);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<MovimentacaoEstoque> listar(int produtoId, LocalDate dataInicio, LocalDate dataFim) {
        List<MovimentacaoEstoque> lista = new ArrayList<>();
        try (Connection con = Banco.conectar();
             Statement  st  = con.createStatement();
             ResultSet  rs  = st.executeQuery(
                     "SELECT * FROM movimentacoes_estoque ORDER BY id DESC")) {
            while (rs.next()) {
                MovimentacaoEstoque m = mapear(rs);
                if (filtrar(m, produtoId, dataInicio, dataFim)) lista.add(m);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return lista;
    }

    private MovimentacaoEstoque mapear(ResultSet rs) throws SQLException {
        return new MovimentacaoEstoque(
                rs.getInt("id"),             rs.getString("data"),
                rs.getInt("produto_id"),     rs.getString("produto_nome"),
                rs.getString("tipo"),        rs.getDouble("quantidade"),
                rs.getString("motivo"),      rs.getString("operador"),
                rs.getString("observacao"));
    }

    private boolean filtrar(MovimentacaoEstoque m, int produtoId,
                             LocalDate ini, LocalDate fim) {
        if (produtoId > 0 && m.getProdutoId() != produtoId) return false;
        if (ini != null || fim != null) {
            try {
                LocalDate d = LocalDateTime.parse(m.getData(), FMT).toLocalDate();
                if (ini != null && d.isBefore(ini)) return false;
                if (fim != null && d.isAfter(fim))  return false;
            } catch (Exception ignored) {}
        }
        return true;
    }
}
