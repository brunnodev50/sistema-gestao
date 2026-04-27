package com.sistema.service;

import com.sistema.db.Banco;
import com.sistema.model.ItemCarrinho;
import com.sistema.model.ItemVenda;
import com.sistema.model.Venda;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VendaService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void finalizar(List<ItemCarrinho> itens, double descontoPct, String pagamento,
                          String operador, int clienteId, String clienteNome, String observacao) {
        try (Connection con = Banco.conectar()) {
            con.setAutoCommit(false);
            try {
                String data     = LocalDateTime.now().format(FMT);
                double subtotal = itens.stream().mapToDouble(ItemCarrinho::getSubtotal).sum();
                double descVal  = subtotal * descontoPct / 100.0;
                double total    = subtotal - descVal;

                PreparedStatement psV = con.prepareStatement(
                        "INSERT INTO vendas (data,operador,cliente_id,cliente_nome," +
                        "subtotal,desconto,total,pagamento,status,observacao)" +
                        " VALUES (?,?,?,?,?,?,?,?,'Concluída',?)", Statement.RETURN_GENERATED_KEYS);
                psV.setString(1, data);      psV.setString(2, operador);
                psV.setInt   (3, clienteId); psV.setString(4, clienteNome);
                psV.setDouble(5, subtotal);  psV.setDouble(6, descVal);
                psV.setDouble(7, total);     psV.setString(8, pagamento);
                psV.setString(9, observacao == null ? "" : observacao);
                psV.executeUpdate();
                int vendaId = psV.getGeneratedKeys().getInt(1);

                PreparedStatement psI = con.prepareStatement(
                        "INSERT INTO itens_venda (venda_id,produto_id,produto_nome," +
                        "quantidade,preco_unitario,subtotal) VALUES (?,?,?,?,?,?)");
                PreparedStatement psE = con.prepareStatement(
                        "UPDATE produtos SET estoque_atual = estoque_atual - ? WHERE id=?");

                for (ItemCarrinho item : itens) {
                    psI.setInt(1, vendaId);      psI.setInt(2, item.produtoId);
                    psI.setString(3, item.nome); psI.setDouble(4, item.quantidade);
                    psI.setDouble(5, item.precoUnit); psI.setDouble(6, item.getSubtotal());
                    psI.executeUpdate();
                    psE.setDouble(1, item.quantidade); psE.setInt(2, item.produtoId);
                    psE.executeUpdate();
                }

                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw new RuntimeException(e);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    public List<Venda> listarVendas(String operador, String cliente,
                                     LocalDate dataInicio, LocalDate dataFim) {
        List<Venda> lista = new ArrayList<>();
        try (Connection con = Banco.conectar();
             Statement  st  = con.createStatement();
             ResultSet  rs  = st.executeQuery("SELECT * FROM vendas ORDER BY id DESC")) {
            while (rs.next()) {
                Venda v = mapVenda(rs);
                if (filtrar(v, operador, cliente, dataInicio, dataFim)) lista.add(v);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return lista;
    }

    public List<ItemVenda> buscarItens(int vendaId) {
        List<ItemVenda> lista = new ArrayList<>();
        try (Connection con = Banco.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM itens_venda WHERE venda_id = ?")) {
            ps.setInt(1, vendaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new ItemVenda(
                        rs.getInt("id"),            rs.getInt("venda_id"),
                        rs.getInt("produto_id"),    rs.getString("produto_nome"),
                        rs.getDouble("quantidade"), rs.getDouble("preco_unitario"),
                        rs.getDouble("subtotal")));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return lista;
    }

    public void cancelar(int vendaId) {
        try (Connection con = Banco.conectar()) {
            con.setAutoCommit(false);
            try {
                PreparedStatement psChk = con.prepareStatement(
                        "SELECT status FROM vendas WHERE id = ?");
                psChk.setInt(1, vendaId);
                ResultSet rs = psChk.executeQuery();
                if (rs.next() && "Cancelada".equals(rs.getString(1)))
                    throw new RuntimeException("Esta venda já foi cancelada.");

                PreparedStatement psItens = con.prepareStatement(
                        "SELECT produto_id, quantidade FROM itens_venda WHERE venda_id = ?");
                psItens.setInt(1, vendaId);
                ResultSet rsItens = psItens.executeQuery();
                PreparedStatement psEst = con.prepareStatement(
                        "UPDATE produtos SET estoque_atual = estoque_atual + ? WHERE id = ?");
                while (rsItens.next()) {
                    psEst.setDouble(1, rsItens.getDouble("quantidade"));
                    psEst.setInt(2, rsItens.getInt("produto_id"));
                    psEst.executeUpdate();
                }

                PreparedStatement psUp = con.prepareStatement(
                        "UPDATE vendas SET status = 'Cancelada' WHERE id = ?");
                psUp.setInt(1, vendaId);
                psUp.executeUpdate();
                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw new RuntimeException(e);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Venda mapVenda(ResultSet rs) throws SQLException {
        return new Venda(
                rs.getInt("id"),              rs.getString("data"),
                rs.getString("operador"),     rs.getInt("cliente_id"),
                rs.getString("cliente_nome"), rs.getDouble("subtotal"),
                rs.getDouble("desconto"),     rs.getDouble("total"),
                rs.getString("pagamento"),    rs.getString("status"),
                rs.getString("observacao"));
    }

    private boolean filtrar(Venda v, String operador, String cliente,
                             LocalDate ini, LocalDate fim) {
        if (ini != null || fim != null) {
            try {
                LocalDate dv = LocalDateTime.parse(v.getData(), FMT).toLocalDate();
                if (ini != null && dv.isBefore(ini)) return false;
                if (fim != null && dv.isAfter(fim))  return false;
            } catch (Exception ignored) {}
        }
        if (operador != null && !operador.isEmpty() &&
            !v.getOperador().toLowerCase().contains(operador.toLowerCase())) return false;
        if (cliente  != null && !cliente.isEmpty()  &&
            !v.getClienteNome().toLowerCase().contains(cliente.toLowerCase())) return false;
        return true;
    }
}
