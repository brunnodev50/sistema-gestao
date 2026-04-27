package com.sistema.ui;

import com.sistema.model.MovimentacaoEstoque;
import com.sistema.model.Produto;
import com.sistema.service.MovimentacaoService;
import com.sistema.service.ProdutoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoPanel extends JPanel {

    private final ProdutoService      produtoService      = new ProdutoService();
    private final MovimentacaoService movimentacaoService = new MovimentacaoService();

    private static final String[] MOTIVOS_ENTRADA = {
        "Compra", "Devolução de Cliente", "Ajuste de Inventário", "Outros"
    };
    private static final String[] MOTIVOS_SAIDA = {
        "Perda / Avaria", "Devolução ao Fornecedor", "Uso Interno", "Ajuste de Inventário", "Outros"
    };

    // Form
    private List<Produto> produtosLista = new ArrayList<>();
    private JComboBox<String> cbProduto;
    private JLabel lblEstAtual;
    private JRadioButton rbEntrada, rbSaida;
    private JSpinner spinnerQtd;
    private JComboBox<String> cbMotivo;
    private JTextField fObs;

    // Histórico
    private DefaultTableModel modeloHist;
    private JTextField fHistDataIni, fHistDataFim;
    private JComboBox<String> cbHistProduto;
    private final List<Integer> histProdutoIds = new ArrayList<>();

    public MovimentacaoPanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BG_CONTEUDO);
        add(criarTopBar(), BorderLayout.NORTH);
        add(criarCorpo(),  BorderLayout.CENTER);
        carregarProdutos();
        buscarHistorico();
    }

    public void carregar() {
        carregarProdutos();
        buscarHistorico();
    }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Tema.BG_CONTEUDO);
        bar.setBorder(new EmptyBorder(24, 28, 16, 28));
        JLabel titulo = new JLabel("Movimentação de Estoque");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);
        bar.add(titulo, BorderLayout.WEST);
        return bar;
    }

    // ── Corpo ─────────────────────────────────────────────────────────────────

    private JPanel criarCorpo() {
        JPanel corpo = new JPanel(new BorderLayout(0, 16));
        corpo.setOpaque(false);
        corpo.setBorder(new EmptyBorder(0, 28, 28, 28));
        corpo.add(criarFormCard(),      BorderLayout.NORTH);
        corpo.add(criarHistoricoCard(), BorderLayout.CENTER);
        return corpo;
    }

    // ── Formulário ────────────────────────────────────────────────────────────

    private JPanel criarFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(16, 20, 16, 20)));

        JLabel titulo = new JLabel("Nova Movimentação");
        titulo.setFont(Tema.FONTE_SUBTIT);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        cbProduto = new JComboBox<>();
        cbProduto.setFont(Tema.FONTE_NORMAL);
        cbProduto.setPreferredSize(new Dimension(300, 34));
        cbProduto.addActionListener(e -> atualizarEstoqueAtual());

        lblEstAtual = new JLabel("—");
        lblEstAtual.setFont(Tema.FONTE_SUBTIT);
        lblEstAtual.setForeground(Tema.SUCESSO);

        rbEntrada = rb("Entrada"); rbSaida = rb("Saída");
        rbEntrada.setSelected(true);
        ButtonGroup bgTipo = new ButtonGroup();
        bgTipo.add(rbEntrada); bgTipo.add(rbSaida);

        cbMotivo = new JComboBox<>(MOTIVOS_ENTRADA);
        cbMotivo.setFont(Tema.FONTE_NORMAL);
        cbMotivo.setPreferredSize(new Dimension(220, 34));

        rbEntrada.addActionListener(e ->
                cbMotivo.setModel(new DefaultComboBoxModel<>(MOTIVOS_ENTRADA)));
        rbSaida.addActionListener(e ->
                cbMotivo.setModel(new DefaultComboBoxModel<>(MOTIVOS_SAIDA)));

        spinnerQtd = new JSpinner(new SpinnerNumberModel(1.0, 0.01, 99999.0, 1.0));
        spinnerQtd.setFont(Tema.FONTE_NORMAL);
        spinnerQtd.setPreferredSize(new Dimension(110, 34));

        fObs = new JTextField(30);
        fObs.setFont(Tema.FONTE_NORMAL);
        fObs.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(5, 8, 5, 8)));

        // Linha 0: Produto + Estoque atual
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(lbl("Produto:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cbProduto, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        form.add(lbl("Estoque atual:"), gbc);
        gbc.gridx = 3;
        form.add(lblEstAtual, gbc);

        // Linha 1: Tipo + Motivo
        JPanel tipoPnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tipoPnl.setOpaque(false);
        tipoPnl.add(rbEntrada); tipoPnl.add(rbSaida);
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(lbl("Tipo:"), gbc);
        gbc.gridx = 1;
        form.add(tipoPnl, gbc);
        gbc.gridx = 2;
        form.add(lbl("Motivo:"), gbc);
        gbc.gridx = 3;
        form.add(cbMotivo, gbc);

        // Linha 2: Quantidade + Observação
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(lbl("Quantidade:"), gbc);
        gbc.gridx = 1;
        form.add(spinnerQtd, gbc);
        gbc.gridx = 2;
        form.add(lbl("Observação:"), gbc);
        gbc.gridx = 3;
        form.add(fObs, gbc);

        BotaoArredondado btnRegistrar = new BotaoArredondado(
                "Registrar Movimentação", Tema.SUCESSO, new Color(16, 163, 74), 8);
        btnRegistrar.setPreferredSize(new Dimension(230, 40));
        btnRegistrar.addActionListener(e -> registrar());

        JPanel botaoRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botaoRow.setOpaque(false);
        botaoRow.add(btnRegistrar);

        card.add(titulo,    BorderLayout.NORTH);
        card.add(form,      BorderLayout.CENTER);
        card.add(botaoRow,  BorderLayout.SOUTH);
        return card;
    }

    // ── Histórico ─────────────────────────────────────────────────────────────

    private JPanel criarHistoricoCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(16, 20, 16, 20)));

        JLabel titulo = new JLabel("Histórico de Movimentações");
        titulo.setFont(Tema.FONTE_SUBTIT);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        fHistDataIni  = campo(10); fHistDataFim = campo(10);
        cbHistProduto = new JComboBox<>();
        cbHistProduto.setFont(Tema.FONTE_NORMAL);
        cbHistProduto.setPreferredSize(new Dimension(210, 34));

        BotaoArredondado btnBuscar = new BotaoArredondado(
                "Buscar", Tema.ATUALIZAR, Tema.ATUALIZAR_HOV, 8);
        btnBuscar.setPreferredSize(new Dimension(90, 34));
        btnBuscar.addActionListener(e -> buscarHistorico());

        JPanel filtroBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filtroBar.setOpaque(false);
        filtroBar.add(lbl("De:")); filtroBar.add(fHistDataIni);
        filtroBar.add(lbl("Até:")); filtroBar.add(fHistDataFim);
        filtroBar.add(lbl("Produto:")); filtroBar.add(cbHistProduto);
        filtroBar.add(btnBuscar);

        String[] cols = {"Data", "Produto", "Tipo", "Quantidade", "Motivo", "Operador", "Observação"};
        modeloHist = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabela = new JTable(modeloHist);
        tabela.setRowHeight(42);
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

        int[] w = {120, 180, 70, 80, 150, 110, 200};
        for (int i = 0; i < w.length; i++)
            tabela.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer cenR = new DefaultTableCellRenderer();
        cenR.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(3).setCellRenderer(cenR);

        // Tipo colorido: Entrada = verde, Saída = vermelho
        tabela.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setHorizontalAlignment(CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground("Entrada".equals(v) ? new Color(22, 163, 74) : Tema.PERIGO);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);
        topo.add(titulo,    BorderLayout.NORTH);
        topo.add(filtroBar, BorderLayout.SOUTH);

        card.add(topo,   BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ── Lógica ────────────────────────────────────────────────────────────────

    private void carregarProdutos() {
        produtosLista = produtoService.listarAtivos();

        cbProduto.removeAllItems();
        cbProduto.addItem("— Selecione um produto —");
        for (Produto p : produtosLista)
            cbProduto.addItem(p.getCodigo().isEmpty()
                    ? p.getNome() : "[" + p.getCodigo() + "]  " + p.getNome());

        histProdutoIds.clear();
        cbHistProduto.removeAllItems();
        cbHistProduto.addItem("Todos");
        histProdutoIds.add(0);
        for (Produto p : produtosLista) {
            cbHistProduto.addItem(p.getNome());
            histProdutoIds.add(p.getId());
        }
    }

    private void atualizarEstoqueAtual() {
        int idx = cbProduto.getSelectedIndex();
        if (idx <= 0 || idx > produtosLista.size()) {
            lblEstAtual.setText("—");
            lblEstAtual.setForeground(Tema.TEXTO_MUTED);
            return;
        }
        Produto p = produtosLista.get(idx - 1);
        lblEstAtual.setText(String.format("%.2f %s", p.getEstoqueAtual(), p.getUnidade()));
        lblEstAtual.setForeground(
                p.getEstoqueAtual() == 0 ? Tema.PERIGO
                : p.getEstoqueAtual() <= p.getEstoqueMinimo() ? Tema.AVISO
                : Tema.SUCESSO);
    }

    private void registrar() {
        int idx = cbProduto.getSelectedIndex();
        if (idx <= 0 || idx > produtosLista.size()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Produto p   = produtosLista.get(idx - 1);
        String tipo = rbEntrada.isSelected() ? "Entrada" : "Saída";
        double qtd  = ((Number) spinnerQtd.getValue()).doubleValue();

        if ("Saída".equals(tipo) && qtd > p.getEstoqueAtual()) {
            JOptionPane.showMessageDialog(this,
                    String.format("Quantidade indisponível.\nEstoque atual: %.2f %s",
                            p.getEstoqueAtual(), p.getUnidade()),
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String motivo = (String) cbMotivo.getSelectedItem();
        String obs    = fObs.getText().trim();

        int ok = JOptionPane.showConfirmDialog(this,
                String.format("%s de %.2f %s em \"%s\"\nMotivo: %s\n\nConfirmar?",
                        tipo, qtd, p.getUnidade(), p.getNome(), motivo),
                "Confirmar Movimentação", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            movimentacaoService.registrar(p.getId(), p.getNome(), tipo, qtd, motivo, obs);
            cbProduto.setSelectedIndex(0);
            spinnerQtd.setValue(1.0);
            fObs.setText("");
            carregarProdutos();
            buscarHistorico();
            JOptionPane.showMessageDialog(this, "Movimentação registrada com sucesso.",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarHistorico() {
        LocalDate ini = parseData(fHistDataIni.getText().trim());
        LocalDate fim = parseData(fHistDataFim.getText().trim());
        int cbIdx  = cbHistProduto.getSelectedIndex();
        int prodId = (cbIdx > 0 && cbIdx < histProdutoIds.size())
                     ? histProdutoIds.get(cbIdx) : 0;

        List<MovimentacaoEstoque> lista = movimentacaoService.listar(prodId, ini, fim);
        modeloHist.setRowCount(0);
        for (MovimentacaoEstoque m : lista) {
            modeloHist.addRow(new Object[]{
                    m.getData(), m.getProdutoNome(), m.getTipo(),
                    String.format("%.2f", m.getQuantidade()),
                    m.getMotivo(), m.getOperador(), m.getObservacao()
            });
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private LocalDate parseData(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return LocalDate.parse(s, DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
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

    private JRadioButton rb(String texto) {
        JRadioButton r = new JRadioButton(texto);
        r.setFont(Tema.FONTE_NORMAL);
        r.setOpaque(false);
        r.setForeground(Tema.TEXTO_ESCURO);
        r.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return r;
    }
}
