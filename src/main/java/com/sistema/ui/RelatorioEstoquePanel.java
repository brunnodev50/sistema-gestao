package com.sistema.ui;

import com.sistema.model.Produto;
import com.sistema.service.ProdutoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class RelatorioEstoquePanel extends JPanel {

    private final ProdutoService produtoService = new ProdutoService();

    private DefaultTableModel modelo;
    private JCheckBox cbApenasAbaixo;
    private JLabel lblTotal, lblOk, lblAtencao, lblCritico;

    public RelatorioEstoquePanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BG_CONTEUDO);
        add(criarTopBar(), BorderLayout.NORTH);
        add(criarCorpo(),  BorderLayout.CENTER);
        carregar();
    }

    public void carregar() {
        List<Produto> todos = produtoService.listarTodos();
        long total   = todos.size();
        long critico = todos.stream().filter(p -> p.getEstoqueAtual() == 0).count();
        long atencao = todos.stream().filter(
                p -> p.getEstoqueAtual() > 0 && p.getEstoqueAtual() <= p.getEstoqueMinimo()).count();
        long ok      = total - critico - atencao;

        lblTotal.setText(String.valueOf(total));
        lblOk.setText(String.valueOf(ok));
        lblAtencao.setText(String.valueOf(atencao));
        lblCritico.setText(String.valueOf(critico));

        List<Produto> lista = cbApenasAbaixo.isSelected()
                ? produtoService.listarAbaixoDoMinimo() : todos;

        modelo.setRowCount(0);
        for (Produto p : lista) {
            String sit;
            if (p.getEstoqueAtual() == 0)                         sit = "Crítico";
            else if (p.getEstoqueAtual() <= p.getEstoqueMinimo()) sit = "Atenção";
            else                                                   sit = "OK";
            modelo.addRow(new Object[]{
                    p.getCodigo(), p.getNome(), p.getCategoria(), p.getUnidade(),
                    String.format("%.2f", p.getEstoqueAtual()),
                    String.format("%.2f", p.getEstoqueMinimo()),
                    moeda(p.getPrecoVenda()), p.getStatus(), sit
            });
        }
    }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Tema.BG_CONTEUDO);
        bar.setBorder(new EmptyBorder(24, 28, 16, 28));
        JLabel titulo = new JLabel("Relatório de Estoque");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);
        bar.add(titulo, BorderLayout.WEST);
        return bar;
    }

    // ── Corpo ─────────────────────────────────────────────────────────────────

    private JPanel criarCorpo() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 28, 28, 28));

        lblTotal   = new JLabel("0"); lblOk     = new JLabel("0");
        lblAtencao = new JLabel("0"); lblCritico = new JLabel("0");

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.add(criarCard("Total de Produtos", lblTotal,   Tema.PRIMARIA));
        cards.add(criarCard("Estoque OK",        lblOk,      Tema.SUCESSO));
        cards.add(criarCard("Atenção (≤ mín.)",  lblAtencao, Tema.AVISO));
        cards.add(criarCard("Crítico (zerado)",  lblCritico, Tema.PERIGO));

        cbApenasAbaixo = new JCheckBox("Mostrar apenas abaixo do mínimo");
        cbApenasAbaixo.setFont(Tema.FONTE_NORMAL);
        cbApenasAbaixo.setOpaque(false);
        cbApenasAbaixo.setForeground(Tema.TEXTO_ESCURO);
        cbApenasAbaixo.addActionListener(e -> carregar());

        BotaoArredondado btnAtt = new BotaoArredondado(
                "Atualizar", Tema.ATUALIZAR, Tema.ATUALIZAR_HOV, 8);
        btnAtt.setPreferredSize(new Dimension(120, 34));
        btnAtt.addActionListener(e -> carregar());

        JPanel filtroBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        filtroBar.setBackground(Color.WHITE);
        filtroBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(8, 16, 8, 16)));
        filtroBar.add(cbApenasAbaixo);
        filtroBar.add(btnAtt);

        JPanel topo = new JPanel(new BorderLayout(0, 14));
        topo.setOpaque(false);
        topo.add(cards,     BorderLayout.NORTH);
        topo.add(filtroBar, BorderLayout.SOUTH);

        p.add(topo,          BorderLayout.NORTH);
        p.add(criarTabela(), BorderLayout.CENTER);
        return p;
    }

    // ── Tabela ────────────────────────────────────────────────────────────────

    private JScrollPane criarTabela() {
        String[] cols = {"Código", "Nome", "Categoria", "Un.", "Estoque", "Mínimo",
                         "Preço Venda", "Status", "Situação"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(46);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(Tema.BORDA);
        tabela.setBackground(Color.WHITE);
        tabela.setSelectionBackground(Tema.SELECAO);
        tabela.setFont(Tema.FONTE_NORMAL);
        tabela.setForeground(Tema.TEXTO_ESCURO);
        tabela.setFillsViewportHeight(true);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(Tema.HEADER_TAB);
        header.setForeground(Color.WHITE);
        header.setFont(Tema.FONTE_HEADER);
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);

        int[] w = {80, 200, 100, 50, 80, 80, 110, 80, 90};
        for (int i = 0; i < w.length; i++)
            tabela.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer cenR = new DefaultTableCellRenderer();
        cenR.setHorizontalAlignment(SwingConstants.CENTER);
        for (int c : new int[]{3, 4, 5, 7, 8})
            tabela.getColumnModel().getColumn(c).setCellRenderer(cenR);

        DefaultTableCellRenderer dirR = new DefaultTableCellRenderer();
        dirR.setHorizontalAlignment(SwingConstants.RIGHT);
        tabela.getColumnModel().getColumn(6).setCellRenderer(dirR);

        // Coluna Estoque — fundo colorido por situação
        tabela.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(CENTER);
                if (!sel) {
                    String sit = (String) modelo.getValueAt(r, 8);
                    if ("Crítico".equals(sit))      setBackground(new Color(254, 226, 226));
                    else if ("Atenção".equals(sit)) setBackground(new Color(254, 243, 199));
                    else                            setBackground(Color.WHITE);
                }
                return this;
            }
        });

        // Coluna Situação — texto colorido
        tabela.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                switch (String.valueOf(v)) {
                    case "OK":      setForeground(new Color(22, 163, 74));  break;
                    case "Atenção": setForeground(new Color(217, 119, 6)); break;
                    default:        setForeground(Tema.PERIGO);             break;
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    // ── Card ─────────────────────────────────────────────────────────────────

    private JPanel criarCard(String titulo, JLabel valor, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        JLabel lTit = new JLabel(titulo);
        lTit.setFont(Tema.FONTE_NORMAL);
        lTit.setForeground(Tema.TEXTO_MUTED);
        valor.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valor.setForeground(accent);
        card.add(lTit,  BorderLayout.NORTH);
        card.add(valor, BorderLayout.CENTER);
        return card;
    }

    private static String moeda(double v) {
        return "R$ " + String.format(java.util.Locale.US, "%.2f", v).replace(".", ",");
    }
}
