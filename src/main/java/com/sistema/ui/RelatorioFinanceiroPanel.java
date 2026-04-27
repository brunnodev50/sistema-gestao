package com.sistema.ui;

import com.sistema.model.Venda;
import com.sistema.service.VendaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class RelatorioFinanceiroPanel extends JPanel {

    private final VendaService vendaService = new VendaService();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JToggleButton[] btnPeriodos;
    private JPanel painelPersonalizado;
    private JTextField fDataIni, fDataFim;
    private JLabel lblNumVendas, lblBruto, lblDescontos, lblLiquido;
    private DefaultTableModel modeloPag;

    public RelatorioFinanceiroPanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BG_CONTEUDO);
        add(criarTopBar(), BorderLayout.NORTH);
        add(criarCorpo(),  BorderLayout.CENTER);
        btnPeriodos[2].setSelected(true);   // "Este Mês" padrão
        buscar();
    }

    public void carregar() { buscar(); }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Tema.BG_CONTEUDO);
        bar.setBorder(new EmptyBorder(24, 28, 16, 28));
        JLabel titulo = new JLabel("Relatório Financeiro");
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
        p.add(criarSeletorPeriodo(), BorderLayout.NORTH);
        p.add(criarPainelDados(),    BorderLayout.CENTER);
        return p;
    }

    // ── Seletor de período ────────────────────────────────────────────────────

    private JPanel criarSeletorPeriodo() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(8, 16, 8, 16)));

        String[] labels = {"Hoje", "Esta Semana", "Este Mês", "Este Ano", "Personalizado"};
        btnPeriodos = new JToggleButton[labels.length];
        ButtonGroup bg = new ButtonGroup();
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            btnPeriodos[i] = criarBtnPeriodo(labels[i]);
            bg.add(btnPeriodos[i]);
            p.add(btnPeriodos[i]);
            btnPeriodos[i].addActionListener(e -> {
                painelPersonalizado.setVisible(idx == 4);
                if (idx != 4) buscar();
            });
        }

        // Painel personalizado
        fDataIni = campoData(); fDataFim = campoData();
        BotaoArredondado btnBuscar = new BotaoArredondado(
                "Buscar", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        btnBuscar.setPreferredSize(new Dimension(100, 32));
        btnBuscar.addActionListener(e -> buscar());

        painelPersonalizado = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelPersonalizado.setOpaque(false);
        painelPersonalizado.setVisible(false);
        JLabel lDe  = lbl("De:"); JLabel lAte = lbl("Até:");
        painelPersonalizado.add(lDe);  painelPersonalizado.add(fDataIni);
        painelPersonalizado.add(lAte); painelPersonalizado.add(fDataFim);
        painelPersonalizado.add(btnBuscar);
        p.add(painelPersonalizado);
        return p;
    }

    private JToggleButton criarBtnPeriodo(String texto) {
        JToggleButton btn = new JToggleButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(Tema.PRIMARIA);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(Color.WHITE);
                } else {
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(Tema.TEXTO_MUTED);
                }
                g2.setFont(Tema.FONTE_NORMAL);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected() ? Tema.PRIMARIA : Tema.BORDA);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(115, 32));
        return btn;
    }

    // ── Painel de dados ───────────────────────────────────────────────────────

    private JPanel criarPainelDados() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);

        lblNumVendas = new JLabel("0");
        lblBruto     = new JLabel("R$ 0,00");
        lblDescontos = new JLabel("R$ 0,00");
        lblLiquido   = new JLabel("R$ 0,00");

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.add(criarCard("Nº de Vendas",       lblNumVendas, Tema.PRIMARIA));
        cards.add(criarCard("Faturamento Bruto",  lblBruto,     new Color(16, 163, 127)));
        cards.add(criarCard("Total Descontos",    lblDescontos, Tema.AVISO));
        cards.add(criarCard("Faturamento Líquido",lblLiquido,   Tema.SUCESSO));

        // Tabela por forma de pagamento
        String[] cols = {"Forma de Pagamento", "Qtd", "Total", "%"};
        modeloPag = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabPag = new JTable(modeloPag);
        tabPag.setRowHeight(40);
        tabPag.setShowVerticalLines(false);
        tabPag.setShowHorizontalLines(true);
        tabPag.setGridColor(Tema.BORDA);
        tabPag.setBackground(Color.WHITE);
        tabPag.setFont(Tema.FONTE_NORMAL);
        tabPag.setForeground(Tema.TEXTO_ESCURO);
        tabPag.setFillsViewportHeight(true);
        tabPag.setSelectionBackground(Tema.SELECAO);

        JTableHeader header = tabPag.getTableHeader();
        header.setBackground(Tema.HEADER_TAB);
        header.setForeground(Color.WHITE);
        header.setFont(Tema.FONTE_HEADER);
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);

        tabPag.getColumnModel().getColumn(0).setPreferredWidth(220);
        tabPag.getColumnModel().getColumn(1).setPreferredWidth(60);
        tabPag.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabPag.getColumnModel().getColumn(3).setPreferredWidth(70);

        DefaultTableCellRenderer cenR = new DefaultTableCellRenderer();
        cenR.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer dirR = new DefaultTableCellRenderer();
        dirR.setHorizontalAlignment(SwingConstants.RIGHT);
        tabPag.getColumnModel().getColumn(1).setCellRenderer(cenR);
        tabPag.getColumnModel().getColumn(2).setCellRenderer(dirR);
        tabPag.getColumnModel().getColumn(3).setCellRenderer(cenR);

        JScrollPane scrollPag = new JScrollPane(tabPag);
        scrollPag.setBorder(BorderFactory.createEmptyBorder());
        scrollPag.getViewport().setBackground(Color.WHITE);

        JPanel cardPag = new JPanel(new BorderLayout());
        cardPag.setBackground(Color.WHITE);
        cardPag.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        JLabel titPag = new JLabel("  Vendas por Forma de Pagamento");
        titPag.setFont(Tema.FONTE_SUBTIT);
        titPag.setForeground(Tema.TEXTO_ESCURO);
        titPag.setBorder(new EmptyBorder(12, 4, 8, 0));
        cardPag.add(titPag,    BorderLayout.NORTH);
        cardPag.add(scrollPag, BorderLayout.CENTER);

        p.add(cards,   BorderLayout.NORTH);
        p.add(cardPag, BorderLayout.CENTER);
        return p;
    }

    private JPanel criarCard(String titulo, JLabel valor, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.BORDA),
                        new EmptyBorder(14, 18, 14, 18))));
        JLabel lTit = new JLabel(titulo);
        lTit.setFont(Tema.FONTE_NORMAL);
        lTit.setForeground(Tema.TEXTO_MUTED);
        valor.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valor.setForeground(accent);
        card.add(lTit,  BorderLayout.NORTH);
        card.add(valor, BorderLayout.CENTER);
        return card;
    }

    // ── Lógica ────────────────────────────────────────────────────────────────

    private void buscar() {
        LocalDate[] range = obterPeriodo();
        List<Venda> todas = vendaService.listarVendas("", "", range[0], range[1]);
        List<Venda> vendas = todas.stream()
                .filter(v -> !"Cancelada".equals(v.getStatus()))
                .collect(Collectors.toList());

        long   num   = vendas.size();
        double bruto = vendas.stream().mapToDouble(Venda::getSubtotal).sum();
        double desc  = vendas.stream().mapToDouble(Venda::getDesconto).sum();
        double liq   = vendas.stream().mapToDouble(Venda::getTotal).sum();

        lblNumVendas.setText(String.valueOf(num));
        lblBruto.setText(moeda(bruto));
        lblDescontos.setText(moeda(desc));
        lblLiquido.setText(moeda(liq));

        // Agrupamento por forma de pagamento
        Map<String, double[]> byPag = new LinkedHashMap<>();
        for (Venda v : vendas) {
            String pag = v.getPagamento() == null ? "—" : v.getPagamento();
            byPag.computeIfAbsent(pag, k -> new double[]{0, 0});
            byPag.get(pag)[0]++;
            byPag.get(pag)[1] += v.getTotal();
        }

        modeloPag.setRowCount(0);
        for (Map.Entry<String, double[]> e : byPag.entrySet()) {
            double pct = liq > 0 ? (e.getValue()[1] / liq * 100) : 0;
            modeloPag.addRow(new Object[]{
                    e.getKey(),
                    (int) e.getValue()[0],
                    moeda(e.getValue()[1]),
                    String.format("%.1f%%", pct)
            });
        }
    }

    private LocalDate[] obterPeriodo() {
        LocalDate hoje = LocalDate.now();
        if (btnPeriodos[0].isSelected()) return new LocalDate[]{hoje, hoje};
        if (btnPeriodos[1].isSelected()) return new LocalDate[]{hoje.with(DayOfWeek.MONDAY), hoje};
        if (btnPeriodos[2].isSelected()) return new LocalDate[]{hoje.withDayOfMonth(1), hoje};
        if (btnPeriodos[3].isSelected()) return new LocalDate[]{hoje.withDayOfYear(1), hoje};
        // Personalizado
        return new LocalDate[]{
                parseData(fDataIni != null ? fDataIni.getText().trim() : ""),
                parseData(fDataFim != null ? fDataFim.getText().trim() : "")
        };
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private LocalDate parseData(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return LocalDate.parse(s, FMT); }
        catch (Exception ignored) { return null; }
    }

    private JTextField campoData() {
        JTextField f = new JTextField(10);
        f.setFont(Tema.FONTE_NORMAL);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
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
