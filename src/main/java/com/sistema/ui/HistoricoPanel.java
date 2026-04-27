package com.sistema.ui;

import com.sistema.model.ItemVenda;
import com.sistema.model.Venda;
import com.sistema.service.VendaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoricoPanel extends JPanel {

    private final VendaService vendaService = new VendaService();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DefaultTableModel modelo;
    private JTable tabela;
    private final List<Integer> vendaIds    = new ArrayList<>();
    private final List<Venda>   vendasLista = new ArrayList<>();
    private JTextField fDataIni, fDataFim, fOperador, fCliente;
    private JLabel lblStatus;

    public HistoricoPanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BG_CONTEUDO);
        add(criarTopBar(), BorderLayout.NORTH);
        add(criarCorpo(),  BorderLayout.CENTER);
        carregar();
    }

    public void carregar() { buscar(); }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Tema.BG_CONTEUDO);
        bar.setBorder(new EmptyBorder(24, 28, 16, 28));
        JLabel titulo = new JLabel("Histórico de Vendas");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);
        bar.add(titulo, BorderLayout.WEST);
        return bar;
    }

    // ── Corpo ─────────────────────────────────────────────────────────────────

    private JPanel criarCorpo() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 28, 28, 28));
        p.add(criarFiltros(), BorderLayout.NORTH);
        p.add(criarTabela(), BorderLayout.CENTER);
        p.add(criarRodape(), BorderLayout.SOUTH);
        return p;
    }

    // ── Filtros ───────────────────────────────────────────────────────────────

    private JPanel criarFiltros() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(8, 16, 8, 16)));

        fDataIni  = campo(10); fDataFim  = campo(10);
        fOperador = campo(12); fCliente  = campo(12);

        BotaoArredondado btnBuscar = new BotaoArredondado(
                "Buscar", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        btnBuscar.setPreferredSize(new Dimension(100, 34));
        btnBuscar.addActionListener(e -> buscar());

        BotaoArredondado btnLimpar = new BotaoArredondado(
                "Limpar", new Color(100,100,120), new Color(80,80,100), 8);
        btnLimpar.setPreferredSize(new Dimension(90, 34));
        btnLimpar.addActionListener(e -> {
            fDataIni.setText(""); fDataFim.setText("");
            fOperador.setText(""); fCliente.setText(""); buscar();
        });

        p.add(lbl("De (dd/MM/aaaa):")); p.add(fDataIni);
        p.add(lbl("Até:"));              p.add(fDataFim);
        p.add(lbl("Operador:"));         p.add(fOperador);
        p.add(lbl("Cliente:"));          p.add(fCliente);
        p.add(btnBuscar); p.add(btnLimpar);
        return p;
    }

    // ── Tabela ────────────────────────────────────────────────────────────────

    private JPanel criarTabela() {
        String[] cols = {"ID", "Data", "Operador", "Cliente",
                         "Subtotal", "Desconto", "Total", "Pagamento", "Status"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabela = new JTable(modelo);
        tabela.setRowHeight(46);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(Tema.BORDA);
        tabela.setBackground(Color.WHITE);
        tabela.setSelectionBackground(Tema.SELECAO);
        tabela.setFont(Tema.FONTE_NORMAL);
        tabela.setForeground(Tema.TEXTO_ESCURO);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(Tema.HEADER_TAB);
        header.setForeground(Color.WHITE);
        header.setFont(Tema.FONTE_HEADER);
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);

        // Ocultar ID
        tabela.getColumnModel().getColumn(0).setMaxWidth(0);
        tabela.getColumnModel().getColumn(0).setMinWidth(0);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(0);

        int[] w = {0, 130, 120, 150, 100, 90, 100, 120, 90};
        for (int i = 1; i < w.length; i++)
            tabela.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer dirR = new DefaultTableCellRenderer();
        dirR.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : new int[]{4, 5, 6})
            tabela.getColumnModel().getColumn(c).setCellRenderer(dirR);

        tabela.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground("Concluída".equals(v) ? new Color(22, 163, 74) : Tema.PERIGO);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ── Rodapé ────────────────────────────────────────────────────────────────

    private JPanel criarRodape() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoes.setOpaque(false);

        BotaoArredondado btnCupom = new BotaoArredondado(
                "Ver Cupom", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        btnCupom.setPreferredSize(new Dimension(140, 38));
        btnCupom.addActionListener(e -> verCupom());

        BotaoArredondado btnCancelar = new BotaoArredondado(
                "Cancelar Venda", Tema.PERIGO, Tema.PERIGO_HOV, 8);
        btnCancelar.setPreferredSize(new Dimension(160, 38));
        btnCancelar.addActionListener(e -> cancelarVenda());

        botoes.add(btnCupom); botoes.add(btnCancelar);

        lblStatus = new JLabel("Nenhuma venda carregada");
        lblStatus.setFont(Tema.FONTE_NORMAL);
        lblStatus.setForeground(Tema.TEXTO_MUTED);

        p.add(botoes,    BorderLayout.WEST);
        p.add(lblStatus, BorderLayout.EAST);
        return p;
    }

    // ── Lógica ────────────────────────────────────────────────────────────────

    private void buscar() {
        LocalDate ini = parseData(fDataIni.getText().trim());
        LocalDate fim = parseData(fDataFim.getText().trim());
        List<Venda> lista = vendaService.listarVendas(
                fOperador.getText().trim(), fCliente.getText().trim(), ini, fim);

        vendaIds.clear();
        vendasLista.clear();
        modelo.setRowCount(0);
        for (Venda v : lista) {
            vendaIds.add(v.getId());
            vendasLista.add(v);
            modelo.addRow(new Object[]{
                v.getId(), v.getData(), v.getOperador(),
                v.getClienteNome().isEmpty() ? "—" : v.getClienteNome(),
                moeda(v.getSubtotal()), moeda(v.getDesconto()),
                moeda(v.getTotal()), v.getPagamento(), v.getStatus()
            });
        }
        lblStatus.setText(lista.size() + " venda(s) encontrada(s)");
    }

    private void verCupom() {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma venda.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int vendaId    = vendaIds.get(row);
        Venda venda    = vendasLista.get(row);
        String data    = (String) modelo.getValueAt(row, 1);
        String op      = (String) modelo.getValueAt(row, 2);
        String cliente = (String) modelo.getValueAt(row, 3);
        String pag     = (String) modelo.getValueAt(row, 7);
        String status  = (String) modelo.getValueAt(row, 8);
        mostrarCupom(vendaId, data, op, cliente, pag, status,
                     venda.getObservacao(), vendaService.buscarItens(vendaId));
    }

    private void cancelarVenda() {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma venda.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Cancelada".equals(modelo.getValueAt(row, 8))) {
            JOptionPane.showMessageDialog(this, "Esta venda já está cancelada.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int vendaId = vendaIds.get(row);
        int ok = JOptionPane.showConfirmDialog(this,
                "Cancelar a venda #" + vendaId + "?\nO estoque será restaurado.",
                "Confirmar Cancelamento", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            vendaService.cancelar(vendaId);
            buscar();
            JOptionPane.showMessageDialog(this,
                    "Venda cancelada e estoque restaurado.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarCupom(int vendaId, String data, String operador, String cliente,
                               String pagamento, String status,
                               String observacao, List<ItemVenda> itens) {
        StringBuilder sb = new StringBuilder();
        sb.append("================================================\n");
        sb.append("              CUPOM DE VENDA                    \n");
        sb.append("================================================\n");
        sb.append(String.format("Venda #:  %d%n", vendaId));
        sb.append(String.format("Data:     %s%n", data));
        sb.append(String.format("Operador: %s%n", operador));
        sb.append(String.format("Cliente:  %s%n", cliente));
        sb.append(String.format("Status:   %s%n", status));
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-28s %5s  %10s%n", "PRODUTO", "QTD", "SUBTOTAL"));
        sb.append("------------------------------------------------\n");
        double totalBruto = 0;
        for (ItemVenda item : itens) {
            String nome = item.getProdutoNome().length() > 26
                    ? item.getProdutoNome().substring(0, 26) : item.getProdutoNome();
            sb.append(String.format("%-28s %5.1f  %10s%n",
                    nome, item.getQuantidade(), moeda(item.getSubtotal())));
            totalBruto += item.getSubtotal();
        }
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-34s %10s%n", "TOTAL:", moeda(totalBruto)));
        sb.append(String.format("Pagamento: %s%n", pagamento));
        if (observacao != null && !observacao.isEmpty())
            sb.append(String.format("Obs.:      %s%n", observacao));
        sb.append("================================================\n");
        sb.append("          Obrigado pela preferência!            \n");
        sb.append("================================================\n");

        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        ta.setBackground(Color.WHITE);
        ta.setBorder(new EmptyBorder(12, 16, 12, 16));

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Cupom #" + vendaId, true);
        dlg.setSize(480, 560);
        dlg.setLocationRelativeTo(this);

        BotaoArredondado btnImp = new BotaoArredondado(
                "Imprimir", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        BotaoArredondado btnFch = new BotaoArredondado(
                "Fechar", new Color(100,100,120), new Color(80,80,100), 8);
        btnImp.addActionListener(e -> {
            try { ta.print(null, null, true, null, null, true); }
            catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dlg, "Erro ao imprimir.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnFch.addActionListener(e -> dlg.dispose());

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBorder(new EmptyBorder(8, 16, 12, 16));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnImp); btnPanel.add(btnFch);

        JScrollPane scroll = new JScrollPane(ta);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        dlg.setLayout(new BorderLayout());
        dlg.add(scroll,    BorderLayout.CENTER);
        dlg.add(btnPanel,  BorderLayout.SOUTH);
        dlg.getContentPane().setBackground(Color.WHITE);
        dlg.setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private LocalDate parseData(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return LocalDate.parse(s, FMT); }
        catch (Exception ignored) { return null; }
    }

    private JTextField campo(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(Tema.FONTE_NORMAL);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JLabel lbl(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_NORMAL);
        l.setForeground(Tema.TEXTO_ESCURO);
        return l;
    }

    private static String moeda(double v) {
        return "R$ " + String.format(java.util.Locale.US, "%.2f", v).replace(".", ",");
    }
}
