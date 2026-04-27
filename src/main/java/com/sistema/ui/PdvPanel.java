package com.sistema.ui;

import com.sistema.SessaoAtual;
import com.sistema.model.Cliente;
import com.sistema.model.ItemCarrinho;
import com.sistema.model.Produto;
import com.sistema.service.ClienteService;
import com.sistema.service.ProdutoService;
import com.sistema.service.VendaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PdvPanel extends JPanel {

    private final ProdutoService produtoService = new ProdutoService();
    private final VendaService   vendaService   = new VendaService();
    private final ClienteService clienteService = new ClienteService();

    // Produtos
    private DefaultTableModel modeloProdutos;
    private JTable tabelaProdutos;
    private final List<Produto> produtosLista = new ArrayList<>();
    private CampoTexto campoBusca;
    private JSpinner spinnerQtd;

    // Carrinho
    private CartModel cartModel;
    private JTable tabelaCart;
    private JComboBox<String> cbCliente;
    private final List<Integer> clienteIds = new ArrayList<>();

    // Totais
    private JSpinner spinnerDesconto;
    private JLabel lblSubtotal;
    private JLabel lblDescValor;
    private JLabel lblTotal;
    private JRadioButton rbDinheiro, rbDebito, rbCredito, rbPix;
    private JPanel painelTroco;
    private JTextField fRecebido;
    private JLabel lblTroco;
    private JTextField fObs;

    public PdvPanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BG_CONTEUDO);
        add(criarTopBar(), BorderLayout.NORTH);

        JPanel corpo = new JPanel(new BorderLayout(16, 0));
        corpo.setBackground(Tema.BG_CONTEUDO);
        corpo.setBorder(new EmptyBorder(0, 28, 28, 28));
        corpo.add(criarPainelProdutos(), BorderLayout.WEST);
        corpo.add(criarPainelCarrinho(), BorderLayout.CENTER);
        add(corpo, BorderLayout.CENTER);

        recarregarProdutos(produtoService.listarAtivos());
        carregarClientes();
        registrarAtalhosGlobais();

        // Foca o campo de busca automaticamente ao exibir o painel (necessário para leitor de barras)
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {
                SwingUtilities.invokeLater(() -> campoBusca.requestFocusInWindow());
            }
        });
    }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Tema.BG_CONTEUDO);
        bar.setBorder(new EmptyBorder(24, 28, 16, 28));
        JLabel titulo = new JLabel("PDV — Ponto de Venda");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);
        JLabel dica = new JLabel("F10 = Finalizar  |  Delete = Remover  |  Enter/Scan = Adicionar  |  Duplo-clique no preço = Editar");
        dica.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dica.setForeground(Tema.TEXTO_MUTED);
        bar.add(titulo, BorderLayout.WEST);
        bar.add(dica,   BorderLayout.EAST);
        return bar;
    }

    // ── Painel Produtos (esquerda) ────────────────────────────────────────────

    private JPanel criarPainelProdutos() {
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setOpaque(false);
        painel.setPreferredSize(new Dimension(560, 0));

        campoBusca = new CampoTexto("Buscar por código ou nome… (Enter para adicionar)", 20);
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { filtrarProdutos(); }
            public void removeUpdate(DocumentEvent e)  { filtrarProdutos(); }
            public void changedUpdate(DocumentEvent e) { filtrarProdutos(); }
        });
        // Enter / scan de código de barras → tenta correspondência exata primeiro
        campoBusca.addActionListener(e -> {
            String busca = campoBusca.getText().trim();
            if (!busca.isEmpty()) {
                // Correspondência exata de código (leitor de barras envia código + Enter)
                for (int i = 0; i < modeloProdutos.getRowCount(); i++) {
                    int pid = (int) modeloProdutos.getValueAt(i, 0);
                    Produto match = produtosLista.stream()
                            .filter(x -> x.getId() == pid).findFirst().orElse(null);
                    if (match != null && match.getCodigo().equalsIgnoreCase(busca)) {
                        tabelaProdutos.setRowSelectionInterval(i, i);
                        adicionarProduto();
                        campoBusca.setText("");
                        campoBusca.requestFocus();
                        return;
                    }
                }
            }
            // Sem correspondência exata → adiciona 1º da lista filtrada
            if (modeloProdutos.getRowCount() > 0) {
                tabelaProdutos.setRowSelectionInterval(0, 0);
                adicionarProduto();
                campoBusca.setText("");
                campoBusca.requestFocus();
            }
        });

        String[] cols = {"ID", "Foto", "Código", "Nome", "Preço", "Estoque"};
        modeloProdutos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabelaProdutos = new JTable(modeloProdutos);
        tabelaProdutos.setRowHeight(46);
        tabelaProdutos.setShowVerticalLines(false);
        tabelaProdutos.setShowHorizontalLines(true);
        tabelaProdutos.setGridColor(Tema.BORDA);
        tabelaProdutos.setBackground(Color.WHITE);
        tabelaProdutos.setSelectionBackground(Tema.SELECAO);
        tabelaProdutos.setFont(Tema.FONTE_NORMAL);
        tabelaProdutos.setForeground(Tema.TEXTO_ESCURO);
        tabelaProdutos.setFillsViewportHeight(true);

        // Ocultar coluna ID
        tabelaProdutos.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelaProdutos.getColumnModel().getColumn(0).setMinWidth(0);
        tabelaProdutos.getColumnModel().getColumn(0).setPreferredWidth(0);
        // Foto: largura fixa
        tabelaProdutos.getColumnModel().getColumn(1).setMaxWidth(50);
        tabelaProdutos.getColumnModel().getColumn(1).setMinWidth(50);
        tabelaProdutos.getColumnModel().getColumn(1).setPreferredWidth(50);
        int[] w = {0, 50, 90, 250, 110, 90};
        for (int i = 2; i < w.length; i++)
            tabelaProdutos.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JTableHeader header = tabelaProdutos.getTableHeader();
        header.setBackground(Tema.HEADER_TAB);
        header.setForeground(Color.WHITE);
        header.setFont(Tema.FONTE_HEADER);
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);

        // Thumbnail renderer
        tabelaProdutos.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = new JLabel("", SwingConstants.CENTER);
                l.setBackground(sel ? Tema.SELECAO : Color.WHITE);
                l.setOpaque(true);
                if (v instanceof ImageIcon icon) {
                    l.setIcon(icon);
                } else {
                    l.setText("—");
                    l.setForeground(new Color(209, 213, 219));
                    l.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                }
                return l;
            }
        });

        DefaultTableCellRenderer dirR = new DefaultTableCellRenderer();
        dirR.setHorizontalAlignment(SwingConstants.RIGHT);
        tabelaProdutos.getColumnModel().getColumn(4).setCellRenderer(dirR);
        DefaultTableCellRenderer cenR = new DefaultTableCellRenderer();
        cenR.setHorizontalAlignment(SwingConstants.CENTER);
        tabelaProdutos.getColumnModel().getColumn(5).setCellRenderer(cenR);

        // Duplo clique → adiciona com qtd do spinner
        tabelaProdutos.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) adicionarProduto();
            }
        });

        JScrollPane scrollProd = new JScrollPane(tabelaProdutos);
        scrollProd.setBorder(BorderFactory.createEmptyBorder());
        scrollProd.getViewport().setBackground(Color.WHITE);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        card.add(scrollProd, BorderLayout.CENTER);

        // Barra de adição
        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        addBar.setBackground(Color.WHITE);
        addBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA));

        JLabel lblQtd = new JLabel("Qtd:");
        lblQtd.setFont(Tema.FONTE_SUBTIT);
        lblQtd.setForeground(Tema.TEXTO_ESCURO);

        spinnerQtd = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 9999.0, 1.0));
        spinnerQtd.setPreferredSize(new Dimension(80, 34));
        spinnerQtd.setFont(Tema.FONTE_NORMAL);

        BotaoArredondado btnAdd = new BotaoArredondado(
                "+ Adicionar (Enter)", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        btnAdd.setPreferredSize(new Dimension(190, 34));
        btnAdd.addActionListener(e -> adicionarProduto());

        addBar.add(lblQtd); addBar.add(spinnerQtd); addBar.add(btnAdd);
        card.add(addBar, BorderLayout.SOUTH);

        painel.add(campoBusca, BorderLayout.NORTH);
        painel.add(card,       BorderLayout.CENTER);
        return painel;
    }

    // ── Painel Carrinho (direita) ─────────────────────────────────────────────

    private JPanel criarPainelCarrinho() {
        JPanel painel = new JPanel(new BorderLayout(0, 0));
        painel.setOpaque(false);

        // Seleção de cliente
        JPanel clienteBar = new JPanel(new BorderLayout(10, 0));
        clienteBar.setBackground(Color.WHITE);
        clienteBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        JLabel lblCli = new JLabel("Cliente:");
        lblCli.setFont(Tema.FONTE_SUBTIT);
        lblCli.setForeground(Tema.TEXTO_ESCURO);
        cbCliente = new JComboBox<>();
        cbCliente.setFont(Tema.FONTE_NORMAL);
        clienteBar.add(lblCli,    BorderLayout.WEST);
        clienteBar.add(cbCliente, BorderLayout.CENTER);

        // Tabela carrinho
        cartModel = new CartModel();
        cartModel.addTableModelListener(e -> atualizarTotais());

        tabelaCart = new JTable(cartModel);
        tabelaCart.setRowHeight(46);
        tabelaCart.setShowVerticalLines(false);
        tabelaCart.setShowHorizontalLines(true);
        tabelaCart.setGridColor(Tema.BORDA);
        tabelaCart.setBackground(Color.WHITE);
        tabelaCart.setSelectionBackground(Tema.SELECAO);
        tabelaCart.setFont(Tema.FONTE_NORMAL);
        tabelaCart.setForeground(Tema.TEXTO_ESCURO);
        tabelaCart.setFillsViewportHeight(true);

        JTableHeader headerCart = tabelaCart.getTableHeader();
        headerCart.setBackground(Tema.HEADER_TAB);
        headerCart.setForeground(Color.WHITE);
        headerCart.setFont(Tema.FONTE_HEADER);
        headerCart.setPreferredSize(new Dimension(0, 44));
        headerCart.setReorderingAllowed(false);

        tabelaCart.getColumnModel().getColumn(0).setPreferredWidth(200);
        tabelaCart.getColumnModel().getColumn(1).setPreferredWidth(55);
        tabelaCart.getColumnModel().getColumn(1).setMaxWidth(70);
        tabelaCart.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabelaCart.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabelaCart.getColumnModel().getColumn(4).setMaxWidth(40);

        DefaultTableCellRenderer cenR = new DefaultTableCellRenderer();
        cenR.setHorizontalAlignment(SwingConstants.CENTER);
        tabelaCart.getColumnModel().getColumn(1).setCellRenderer(cenR);
        DefaultTableCellRenderer dirR = new DefaultTableCellRenderer();
        dirR.setHorizontalAlignment(SwingConstants.RIGHT);
        tabelaCart.getColumnModel().getColumn(2).setCellRenderer(dirR);
        tabelaCart.getColumnModel().getColumn(3).setCellRenderer(dirR);

        // Editor de preço: mostra o valor sem "R$ " para facilitar a edição
        tabelaCart.getColumnModel().getColumn(2).setCellEditor(
                new DefaultCellEditor(new JTextField()) {
                    @Override public Component getTableCellEditorComponent(
                            JTable t, Object value, boolean sel, int r, int c) {
                        String v = String.valueOf(value).replace("R$ ", "").trim();
                        return super.getTableCellEditorComponent(t, v, sel, r, c);
                    }
                });

        tabelaCart.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = new JLabel("×", SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 16));
                l.setForeground(Tema.PERIGO);
                l.setBackground(sel ? Tema.SELECAO : Color.WHITE);
                l.setOpaque(true);
                return l;
            }
        });

        tabelaCart.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (tabelaCart.columnAtPoint(e.getPoint()) == 4) {
                    int row = tabelaCart.rowAtPoint(e.getPoint());
                    if (row >= 0) { cartModel.remover(row); atualizarTotais(); }
                }
            }
        });

        // Delete = remover linha selecionada
        tabelaCart.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "removerLinha");
        tabelaCart.getActionMap().put("removerLinha", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                int row = tabelaCart.getSelectedRow();
                if (row >= 0) { cartModel.remover(row); atualizarTotais(); }
            }
        });

        JScrollPane scrollCart = new JScrollPane(tabelaCart);
        scrollCart.setBorder(BorderFactory.createEmptyBorder());
        scrollCart.getViewport().setBackground(Color.WHITE);

        JPanel cardCart = new JPanel(new BorderLayout());
        cardCart.setBackground(Color.WHITE);
        cardCart.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        cardCart.add(scrollCart, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(clienteBar, BorderLayout.NORTH);
        centro.add(cardCart,   BorderLayout.CENTER);

        painel.add(centro,           BorderLayout.CENTER);
        painel.add(criarPainelTotal(), BorderLayout.SOUTH);
        return painel;
    }

    // ── Painel de totais e pagamento ──────────────────────────────────────────

    private JPanel criarPainelTotal() {
        JPanel painel = new JPanel();
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA),
                new EmptyBorder(14, 18, 14, 18)));
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        // Subtotal
        lblSubtotal = new JLabel("R$ 0,00");
        lblSubtotal.setFont(Tema.FONTE_NORMAL);
        lblSubtotal.setForeground(Tema.TEXTO_ESCURO);
        painel.add(linhaDupla("Subtotal:", lblSubtotal));

        // Desconto
        spinnerDesconto = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        spinnerDesconto.setPreferredSize(new Dimension(60, 26));
        spinnerDesconto.setFont(Tema.FONTE_NORMAL);
        spinnerDesconto.addChangeListener(e -> { atualizarTotais(); calcularTroco(); });
        lblDescValor = new JLabel("R$ 0,00");
        lblDescValor.setFont(Tema.FONTE_NORMAL);
        lblDescValor.setForeground(Tema.TEXTO_MUTED);

        JPanel linhaDesc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        linhaDesc.setOpaque(false); linhaDesc.setAlignmentX(LEFT_ALIGNMENT);
        JLabel ld = new JLabel("Desconto:");
        ld.setFont(Tema.FONTE_NORMAL); ld.setForeground(Tema.TEXTO_ESCURO);
        JLabel lp = new JLabel("%  =");
        lp.setFont(Tema.FONTE_NORMAL); lp.setForeground(Tema.TEXTO_MUTED);
        linhaDesc.add(ld); linhaDesc.add(spinnerDesconto); linhaDesc.add(lp); linhaDesc.add(lblDescValor);
        painel.add(linhaDesc);

        painel.add(Box.createVerticalStrut(6));
        painel.add(sepH());

        // Total
        lblTotal = new JLabel("R$ 0,00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(Tema.PRIMARIA);
        JPanel linhaTotal = new JPanel(new BorderLayout());
        linhaTotal.setOpaque(false);
        linhaTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        linhaTotal.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lt = new JLabel("TOTAL:");
        lt.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lt.setForeground(Tema.TEXTO_ESCURO);
        linhaTotal.add(lt, BorderLayout.WEST);
        linhaTotal.add(lblTotal, BorderLayout.EAST);
        painel.add(linhaTotal);

        painel.add(Box.createVerticalStrut(8));
        painel.add(sepH());
        painel.add(Box.createVerticalStrut(6));

        // Pagamento
        JLabel lblPag = new JLabel("Pagamento:");
        lblPag.setFont(Tema.FONTE_SUBTIT); lblPag.setForeground(Tema.TEXTO_ESCURO);
        lblPag.setAlignmentX(LEFT_ALIGNMENT);
        painel.add(lblPag);
        painel.add(Box.createVerticalStrut(4));

        rbDinheiro = rbPag("Dinheiro");
        rbDebito   = rbPag("Cartão Débito");
        rbCredito  = rbPag("Cartão Crédito");
        rbPix      = rbPag("PIX");
        rbDinheiro.setSelected(true);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbDinheiro); bg.add(rbDebito); bg.add(rbCredito); bg.add(rbPix);

        JPanel gridPag = new JPanel(new GridLayout(2, 2, 10, 2));
        gridPag.setOpaque(false);
        gridPag.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        gridPag.setAlignmentX(LEFT_ALIGNMENT);
        gridPag.add(rbDinheiro); gridPag.add(rbDebito);
        gridPag.add(rbCredito);  gridPag.add(rbPix);
        painel.add(gridPag);

        // ── Troco (Dinheiro) ─────────────────────────────────────
        painelTroco = new JPanel();
        painelTroco.setOpaque(false);
        painelTroco.setLayout(new BoxLayout(painelTroco, BoxLayout.Y_AXIS));
        painelTroco.setAlignmentX(LEFT_ALIGNMENT);

        painelTroco.add(Box.createVerticalStrut(8));
        painelTroco.add(sepH());
        painelTroco.add(Box.createVerticalStrut(6));

        fRecebido = new JTextField(10);
        fRecebido.setFont(Tema.FONTE_NORMAL);
        fRecebido.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(5, 8, 5, 8)));

        JPanel linhaRec = new JPanel(new BorderLayout(10, 0));
        linhaRec.setOpaque(false);
        linhaRec.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        linhaRec.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lRec = new JLabel("Valor recebido:");
        lRec.setFont(Tema.FONTE_SUBTIT); lRec.setForeground(Tema.TEXTO_ESCURO);
        linhaRec.add(lRec,       BorderLayout.WEST);
        linhaRec.add(fRecebido,  BorderLayout.CENTER);
        painelTroco.add(linhaRec);

        lblTroco = new JLabel("---");
        lblTroco.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTroco.setForeground(new Color(22, 163, 74));
        painelTroco.add(Box.createVerticalStrut(4));
        painelTroco.add(linhaDupla("Troco:", lblTroco));

        fRecebido.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { calcularTroco(); }
            public void removeUpdate(DocumentEvent e)  { calcularTroco(); }
            public void changedUpdate(DocumentEvent e) { calcularTroco(); }
        });

        painel.add(painelTroco);

        // Mostrar/ocultar troco
        ActionListener toggleTroco = e -> {
            painelTroco.setVisible(rbDinheiro.isSelected());
            if (!rbDinheiro.isSelected()) { fRecebido.setText(""); lblTroco.setText("---"); }
        };
        rbDinheiro.addActionListener(toggleTroco);
        rbDebito.addActionListener(toggleTroco);
        rbCredito.addActionListener(toggleTroco);
        rbPix.addActionListener(toggleTroco);

        // Observação da venda
        painel.add(Box.createVerticalStrut(6));
        JLabel lblObs = new JLabel("Observação:");
        lblObs.setFont(Tema.FONTE_NORMAL);
        lblObs.setForeground(Tema.TEXTO_ESCURO);
        lblObs.setAlignmentX(LEFT_ALIGNMENT);
        painel.add(lblObs);
        painel.add(Box.createVerticalStrut(2));
        fObs = new JTextField();
        fObs.setFont(Tema.FONTE_NORMAL);
        fObs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        fObs.setAlignmentX(LEFT_ALIGNMENT);
        fObs.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        painel.add(fObs);

        painel.add(Box.createVerticalStrut(10));

        // Botões
        BotaoArredondado btnLimpar    = new BotaoArredondado("Limpar", new Color(100,100,120), new Color(80,80,100), 8);
        BotaoArredondado btnFinalizar = new BotaoArredondado("Finalizar (F10)", Tema.SUCESSO, new Color(16,130,60), 8);

        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        botoes.setAlignmentX(LEFT_ALIGNMENT);
        botoes.add(btnLimpar);
        botoes.add(btnFinalizar);
        painel.add(botoes);

        btnLimpar.addActionListener(e -> limparCarrinho());
        btnFinalizar.addActionListener(e -> finalizarVenda());

        return painel;
    }

    // ── Lógica ────────────────────────────────────────────────────────────────

    private void adicionarProduto() {
        int row = tabelaProdutos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na lista.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int produtoId = (int) modeloProdutos.getValueAt(row, 0);
        Produto p = produtosLista.stream().filter(x -> x.getId() == produtoId).findFirst().orElse(null);
        if (p == null) return;
        if (p.getEstoqueAtual() <= 0) {
            JOptionPane.showMessageDialog(this, "Produto sem estoque.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double qtd = ((Number) spinnerQtd.getValue()).doubleValue();
        cartModel.adicionar(new ItemCarrinho(p.getId(), p.getNome(),
                p.getPrecoVenda(), qtd, p.getEstoqueAtual()));
        atualizarTotais();
        campoBusca.requestFocus();
    }

    private void finalizarVenda() {
        if (cartModel.itens.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Carrinho vazio.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double descPct  = ((Number) spinnerDesconto.getValue()).doubleValue();
        double subtotal = cartModel.calcularSubtotal();
        double descVal  = subtotal * descPct / 100.0;
        double total    = subtotal - descVal;

        String pag = rbDinheiro.isSelected() ? "Dinheiro"
                   : rbDebito.isSelected()   ? "Cartão Débito"
                   : rbCredito.isSelected()  ? "Cartão Crédito" : "PIX";

        double troco = 0;
        if (rbDinheiro.isSelected() && !fRecebido.getText().trim().isEmpty()) {
            try {
                double rec = Double.parseDouble(fRecebido.getText().replace(",", ".").trim());
                if (rec < total) {
                    JOptionPane.showMessageDialog(this,
                            "Valor recebido menor que o total.", "Atenção", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                troco = rec - total;
            } catch (NumberFormatException ignored) {}
        }

        int clienteIdx = cbCliente.getSelectedIndex();
        int    clienteId   = (clienteIdx >= 0 && clienteIdx < clienteIds.size()) ? clienteIds.get(clienteIdx) : 0;
        String clienteNome = clienteIdx > 0 ? (String) cbCliente.getSelectedItem() : "";

        int ok = JOptionPane.showConfirmDialog(this,
                String.format("Confirmar venda?\n\nTotal: %s\nPagamento: %s%s",
                        moeda(total), pag,
                        troco > 0 ? "\nTroco: " + moeda(troco) : ""),
                "Confirmar Venda", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        // Capturar dados antes de limpar
        List<ItemCarrinho> itensVendidos = cartModel.getItens();
        final double trocoFinal = troco;
        final String obsText = fObs.getText().trim();

        try {
            vendaService.finalizar(itensVendidos, descPct, pag,
                    SessaoAtual.nome, clienteId, clienteNome, obsText);

            limparCarrinho();
            recarregarProdutos(produtoService.listarAtivos());

            // Mostrar cupom
            mostrarCupom(itensVendidos, descPct, descVal, total, pag,
                    clienteNome.isEmpty() ? "—" : clienteNome, trocoFinal, obsText);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao finalizar venda:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarCupom(List<ItemCarrinho> itens, double descPct, double descVal,
                               double total, String pagamento, String cliente, double troco,
                               String observacao) {
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        StringBuilder sb = new StringBuilder();
        sb.append("================================================\n");
        sb.append("              CUPOM DE VENDA                    \n");
        sb.append("================================================\n");
        sb.append(String.format("Data:     %s%n", data));
        sb.append(String.format("Operador: %s%n", SessaoAtual.nome));
        sb.append(String.format("Cliente:  %s%n", cliente));
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-28s %5s  %10s%n", "PRODUTO", "QTD", "SUBTOTAL"));
        sb.append("------------------------------------------------\n");
        for (ItemCarrinho item : itens) {
            String nome = item.nome.length() > 26 ? item.nome.substring(0, 26) : item.nome;
            sb.append(String.format("%-28s %5.1f  %10s%n",
                    nome, item.quantidade, moeda(item.getSubtotal())));
        }
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-34s %10s%n", "Subtotal:", moeda(itens.stream().mapToDouble(ItemCarrinho::getSubtotal).sum())));
        if (descPct > 0)
            sb.append(String.format("%-34s %10s%n",
                    String.format("Desconto (%.0f%%):", descPct), "-" + moeda(descVal)));
        sb.append(String.format("%-34s %10s%n", "TOTAL:", moeda(total)));
        sb.append("------------------------------------------------\n");
        sb.append(String.format("Pagamento: %s%n", pagamento));
        if (troco > 0)
            sb.append(String.format("Troco:     %s%n", moeda(troco)));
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
                "Cupom de Venda", true);
        dlg.setSize(480, 600);
        dlg.setLocationRelativeTo(this);

        BotaoArredondado btnImprimir = new BotaoArredondado(
                "Imprimir", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        BotaoArredondado btnFechar = new BotaoArredondado(
                "Fechar", new Color(100, 100, 120), new Color(80, 80, 100), 8);

        btnImprimir.addActionListener(e -> {
            try { ta.print(null, null, true, null, null, true); }
            catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dlg, "Erro ao imprimir.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnFechar.addActionListener(e -> dlg.dispose());

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBorder(new EmptyBorder(8, 16, 12, 16));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnImprimir);
        btnPanel.add(btnFechar);

        JScrollPane scroll = new JScrollPane(ta);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        dlg.setLayout(new BorderLayout());
        dlg.add(scroll,    BorderLayout.CENTER);
        dlg.add(btnPanel,  BorderLayout.SOUTH);
        dlg.getContentPane().setBackground(Color.WHITE);
        dlg.setVisible(true);
    }

    private void limparCarrinho() {
        cartModel.limpar();
        spinnerDesconto.setValue(0);
        fRecebido.setText("");
        fObs.setText("");
        lblTroco.setText("---");
        atualizarTotais();
    }

    private void atualizarTotais() {
        double subtotal = cartModel.calcularSubtotal();
        double descPct  = ((Number) spinnerDesconto.getValue()).doubleValue();
        double descVal  = subtotal * descPct / 100.0;
        double total    = subtotal - descVal;
        lblSubtotal.setText(moeda(subtotal));
        lblDescValor.setText(moeda(descVal));
        lblTotal.setText(moeda(total));
        calcularTroco();
    }

    private void calcularTroco() {
        if (!rbDinheiro.isSelected() || fRecebido == null) return;
        try {
            double rec     = Double.parseDouble(fRecebido.getText().replace(",", ".").trim());
            double subtotal = cartModel.calcularSubtotal();
            double descPct  = ((Number) spinnerDesconto.getValue()).doubleValue();
            double total    = subtotal * (1 - descPct / 100.0);
            double troco    = rec - total;
            lblTroco.setText(moeda(Math.max(troco, 0)));
            lblTroco.setForeground(troco >= 0 ? new Color(22, 163, 74) : Tema.PERIGO);
        } catch (NumberFormatException ignored) {
            lblTroco.setText("---");
        }
    }

    private void filtrarProdutos() {
        String t = campoBusca.getText().trim().toLowerCase();
        List<Produto> base = produtoService.listarAtivos();
        if (t.isEmpty()) { recarregarProdutos(base); return; }
        recarregarProdutos(base.stream()
                .filter(p -> p.getNome().toLowerCase().contains(t)
                          || p.getCodigo().toLowerCase().contains(t))
                .toList());
    }

    private void recarregarProdutos(List<Produto> lista) {
        produtosLista.clear();
        produtosLista.addAll(lista);
        modeloProdutos.setRowCount(0);
        for (Produto p : lista)
            modeloProdutos.addRow(new Object[]{
                p.getId(), criarThumb(p.getImagem(), 38),
                p.getCodigo(), p.getNome(),
                moeda(p.getPrecoVenda()),
                String.format("%.2f %s", p.getEstoqueAtual(), p.getUnidade())});
    }

    private void carregarClientes() {
        clienteIds.clear();
        cbCliente.removeAllItems();
        cbCliente.addItem("(Sem cliente)");
        clienteIds.add(0);
        for (Cliente c : clienteService.listarTodos()) {
            if ("Ativo".equals(c.getStatus())) {
                cbCliente.addItem(c.getNome());
                clienteIds.add(c.getId());
            }
        }
    }

    private void registrarAtalhosGlobais() {
        // F10 = finalizar venda
        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F10, 0), "finalizar");
        getActionMap().put("finalizar", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { finalizarVenda(); }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static ImageIcon criarThumb(byte[] bytes, int size) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            ImageIcon raw = new ImageIcon(bytes);
            int w = raw.getIconWidth(), h = raw.getIconHeight();
            double scale = Math.min((double) size / w, (double) size / h);
            return new ImageIcon(raw.getImage().getScaledInstance(
                    (int)(w * scale), (int)(h * scale), Image.SCALE_SMOOTH));
        } catch (Exception e) { return null; }
    }

    private static String moeda(double v) {
        return "R$ " + String.format(java.util.Locale.US, "%.2f", v).replace(".", ",");
    }

    private JRadioButton rbPag(String texto) {
        JRadioButton rb = new JRadioButton(texto);
        rb.setFont(Tema.FONTE_NORMAL);
        rb.setOpaque(false);
        rb.setForeground(Tema.TEXTO_ESCURO);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return rb;
    }

    private JPanel linhaDupla(String label, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setFont(Tema.FONTE_NORMAL);
        l.setForeground(Tema.TEXTO_ESCURO);
        p.add(l, BorderLayout.WEST);
        p.add(valor, BorderLayout.EAST);
        return p;
    }

    private JSeparator sepH() {
        JSeparator s = new JSeparator();
        s.setForeground(Tema.BORDA);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    // ── CartModel ─────────────────────────────────────────────────────────────

    private static class CartModel extends AbstractTableModel {
        private static final String[] COLS = {"Produto", "Qtd", "Preço Unit.", "Subtotal", "×"};
        final List<ItemCarrinho> itens = new ArrayList<>();

        @Override public int getRowCount()           { return itens.size(); }
        @Override public int getColumnCount()         { return COLS.length; }
        @Override public String getColumnName(int c)  { return COLS[c]; }
        @Override public boolean isCellEditable(int r, int c) { return c == 1 || c == 2; }

        @Override public Object getValueAt(int row, int col) {
            ItemCarrinho it = itens.get(row);
            if (col == 0) return it.nome;
            if (col == 1) return it.quantidade;
            if (col == 2) return moeda(it.precoUnit);
            if (col == 3) return moeda(it.getSubtotal());
            return "×";
        }

        @Override public void setValueAt(Object value, int row, int col) {
            String s = value.toString().replace(",", ".").replace("R$ ", "").trim();
            try {
                if (col == 1) {
                    double qtd = Double.parseDouble(s);
                    ItemCarrinho it = itens.get(row);
                    if (qtd > 0 && qtd <= it.estoqueDisp) { it.quantidade = qtd; fireTableRowsUpdated(row, row); }
                } else if (col == 2) {
                    double preco = Double.parseDouble(s);
                    if (preco > 0) { itens.get(row).precoUnit = preco; fireTableRowsUpdated(row, row); }
                }
            } catch (NumberFormatException ignored) {}
        }

        void adicionar(ItemCarrinho novo) {
            for (int i = 0; i < itens.size(); i++) {
                if (itens.get(i).produtoId == novo.produtoId) {
                    itens.get(i).quantidade = Math.min(
                            itens.get(i).quantidade + novo.quantidade, itens.get(i).estoqueDisp);
                    fireTableRowsUpdated(i, i);
                    return;
                }
            }
            itens.add(novo);
            fireTableRowsInserted(itens.size() - 1, itens.size() - 1);
        }

        void remover(int row) {
            if (row >= 0 && row < itens.size()) { itens.remove(row); fireTableRowsDeleted(row, row); }
        }

        void limpar() {
            int s = itens.size(); itens.clear();
            if (s > 0) fireTableRowsDeleted(0, s - 1);
        }

        List<ItemCarrinho> getItens() { return new ArrayList<>(itens); }

        double calcularSubtotal() {
            return itens.stream().mapToDouble(ItemCarrinho::getSubtotal).sum();
        }

        private static String moeda(double v) {
            return "R$ " + String.format(java.util.Locale.US, "%.2f", v).replace(".", ",");
        }
    }
}
