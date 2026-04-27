package com.sistema.ui;

import com.sistema.model.Produto;
import com.sistema.service.ProdutoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TelaPrincipal extends JFrame {

    private static final Map<String, Set<String>> PERMISSOES = Map.of(
        "Caixa",      Set.of("pdv", "clientes", "historico"),
        "Vendedor",   Set.of("pdv", "clientes", "produtos", "historico", "relFinanceiro"),
        "Estoquista", Set.of("produtos", "fornecedores", "movimentacao", "relEstoque"),
        "Gerente",    Set.of("pdv", "clientes", "produtos", "fornecedores",
                             "movimentacao", "historico", "relEstoque", "relFinanceiro")
    );

    private CardLayout cardLayout;
    private JPanel     contentArea;

    private ItemMenu menuClientes;
    private ItemMenu menuFuncionarios;
    private ItemMenu menuFornecedores;
    private ItemMenu menuProdutos;
    private ItemMenu menuPdv;
    private ItemMenu menuHistorico;
    private ItemMenu menuMovimentacao;
    private ItemMenu menuRelEstoque;
    private ItemMenu menuRelFinanceiro;

    private HistoricoPanel           historicoPanel;
    private RelatorioEstoquePanel    relEstoquePanel;
    private RelatorioFinanceiroPanel relFinanceiroPanel;
    private MovimentacaoPanel        movimentacaoPanel;

    private final String nomeUsuario;
    private final String categoriaUsuario;

    public TelaPrincipal(String nomeUsuario, String categoriaUsuario) {
        this.nomeUsuario      = nomeUsuario;
        this.categoriaUsuario = categoriaUsuario;
        setTitle("Sistema de Gestão");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);
        setContentPane(criarLayout());
        aplicarPermissoes();
        registrarAtalhoBuscaRapida();
        atualizarBadges();
        SwingUtilities.invokeLater(this::verificarEstoqueAlerta);
    }

    // ── Layout ────────────────────────────────────────────────────────────────

    private JPanel criarLayout() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);

        contentArea.add(new ClientePanel(),     "clientes");
        contentArea.add(new FuncionarioPanel(), "funcionarios");
        contentArea.add(new FornecedorPanel(),  "fornecedores");
        contentArea.add(new ProdutoPanel(),     "produtos");
        contentArea.add(new PdvPanel(),         "pdv");

        movimentacaoPanel  = new MovimentacaoPanel();
        historicoPanel     = new HistoricoPanel();
        relEstoquePanel    = new RelatorioEstoquePanel();
        relFinanceiroPanel = new RelatorioFinanceiroPanel();
        contentArea.add(movimentacaoPanel,  "movimentacao");
        contentArea.add(historicoPanel,     "historico");
        contentArea.add(relEstoquePanel,    "relEstoque");
        contentArea.add(relFinanceiroPanel, "relFinanceiro");

        JPanel root = new JPanel(new BorderLayout());
        root.add(criarSidebar(), BorderLayout.WEST);
        root.add(contentArea,   BorderLayout.CENTER);
        return root;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel criarSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBackground(Tema.BG_SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Logo
        JPanel logoArea = new JPanel();
        logoArea.setOpaque(false);
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBorder(new EmptyBorder(32, 24, 24, 24));
        logoArea.setMaximumSize(new Dimension(260, 130));

        JLabel icone = new JLabel("◈");
        icone.setFont(new Font("Segoe UI", Font.BOLD, 32));
        icone.setForeground(Tema.PRIMARIA);
        icone.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nomeApp = new JLabel("GestãoPro");
        nomeApp.setFont(new Font("Segoe UI", Font.BOLD, 17));
        nomeApp.setForeground(Tema.TEXTO_CLARO);
        nomeApp.setAlignmentX(LEFT_ALIGNMENT);

        JLabel versao = new JLabel("v1.0");
        versao.setFont(Tema.FONTE_NORMAL);
        versao.setForeground(Tema.TEXTO_MUTED);
        versao.setAlignmentX(LEFT_ALIGNMENT);

        logoArea.add(icone);
        logoArea.add(Box.createVerticalStrut(8));
        logoArea.add(nomeApp);
        logoArea.add(Box.createVerticalStrut(2));
        logoArea.add(versao);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 20));
        sep.setMaximumSize(new Dimension(260, 1));

        // Itens de menu
        menuClientes      = new ItemMenu("  Clientes",         false);
        menuFuncionarios  = new ItemMenu("  Funcionários",     false);
        menuFornecedores  = new ItemMenu("  Fornecedores",     false);
        menuProdutos      = new ItemMenu("  Produtos",         false);
        menuPdv           = new ItemMenu("  PDV — Vendas",     false);
        menuMovimentacao  = new ItemMenu("  Mov. Estoque",     false);
        menuHistorico     = new ItemMenu("  Histórico Vendas", false);
        menuRelEstoque    = new ItemMenu("  Est. Estoque",     false);
        menuRelFinanceiro = new ItemMenu("  Financeiro",       false);

        menuClientes.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuClientes); cardLayout.show(contentArea, "clientes");
            }
        });
        menuFuncionarios.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuFuncionarios); cardLayout.show(contentArea, "funcionarios");
            }
        });
        menuFornecedores.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuFornecedores); cardLayout.show(contentArea, "fornecedores");
            }
        });
        menuProdutos.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuProdutos); cardLayout.show(contentArea, "produtos");
            }
        });
        menuPdv.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuPdv); cardLayout.show(contentArea, "pdv");
            }
        });
        menuMovimentacao.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuMovimentacao);
                cardLayout.show(contentArea, "movimentacao");
                movimentacaoPanel.carregar();
            }
        });
        menuHistorico.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuHistorico);
                cardLayout.show(contentArea, "historico");
                historicoPanel.carregar();
            }
        });
        menuRelEstoque.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuRelEstoque);
                cardLayout.show(contentArea, "relEstoque");
                relEstoquePanel.carregar();
                atualizarBadges();
            }
        });
        menuRelFinanceiro.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                ativarMenu(menuRelFinanceiro);
                cardLayout.show(contentArea, "relFinanceiro");
                relFinanceiroPanel.carregar();
            }
        });

        // Separadores
        JSeparator sepOp  = sep(); JSeparator sepRel = sep();

        // Área de menu
        JPanel menuArea = new JPanel();
        menuArea.setOpaque(false);
        menuArea.setLayout(new BoxLayout(menuArea, BoxLayout.Y_AXIS));
        menuArea.setBorder(new EmptyBorder(16, 12, 16, 12));

        menuArea.add(secLabel("CADASTROS"));
        menuArea.add(menuClientes);
        menuArea.add(Box.createVerticalStrut(4));
        menuArea.add(menuFuncionarios);
        menuArea.add(Box.createVerticalStrut(4));
        menuArea.add(menuFornecedores);
        menuArea.add(Box.createVerticalStrut(4));
        menuArea.add(menuProdutos);
        menuArea.add(Box.createVerticalStrut(10));
        menuArea.add(sepOp);
        menuArea.add(Box.createVerticalStrut(10));
        menuArea.add(secLabel("OPERAÇÕES"));
        menuArea.add(menuPdv);
        menuArea.add(Box.createVerticalStrut(4));
        menuArea.add(menuMovimentacao);
        menuArea.add(Box.createVerticalStrut(10));
        menuArea.add(sepRel);
        menuArea.add(Box.createVerticalStrut(10));
        menuArea.add(secLabel("RELATÓRIOS"));
        menuArea.add(menuHistorico);
        menuArea.add(Box.createVerticalStrut(4));
        menuArea.add(menuRelEstoque);
        menuArea.add(Box.createVerticalStrut(4));
        menuArea.add(menuRelFinanceiro);

        sidebar.add(logoArea);
        sidebar.add(sep);
        sidebar.add(menuArea);
        sidebar.add(Box.createVerticalGlue());

        // Rodapé
        JPanel rodape = new JPanel();
        rodape.setOpaque(false);
        rodape.setLayout(new BoxLayout(rodape, BoxLayout.Y_AXIS));
        rodape.setBorder(new EmptyBorder(12, 24, 20, 24));
        rodape.setMaximumSize(new Dimension(260, "Admin".equals(categoriaUsuario) ? 185 : 135));

        JLabel usuarioLabel = new JLabel("  " + nomeUsuario);
        usuarioLabel.setFont(Tema.FONTE_SUBTIT);
        usuarioLabel.setForeground(Tema.TEXTO_CLARO);
        usuarioLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel papelLabel = new JLabel(categoriaUsuario);
        papelLabel.setFont(Tema.FONTE_NORMAL);
        papelLabel.setForeground(Tema.TEXTO_MUTED);
        papelLabel.setAlignmentX(LEFT_ALIGNMENT);

        BotaoArredondado btnSair = new BotaoArredondado(
                "Sair", new Color(60, 60, 90), new Color(239, 68, 68), 8);
        btnSair.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnSair.setAlignmentX(LEFT_ALIGNMENT);
        btnSair.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
        });

        rodape.add(usuarioLabel);
        rodape.add(Box.createVerticalStrut(2));
        rodape.add(papelLabel);
        rodape.add(Box.createVerticalStrut(10));
        BotaoArredondado btnPerfil = new BotaoArredondado("Meu Perfil",
                new Color(50, 60, 80), new Color(67, 56, 202), 8);
        btnPerfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnPerfil.setAlignmentX(LEFT_ALIGNMENT);
        btnPerfil.addActionListener(ev -> new MeuPerfilDialog(TelaPrincipal.this).setVisible(true));
        rodape.add(btnPerfil);
        if ("Admin".equals(categoriaUsuario)) {
            BotaoArredondado btnEmail = new BotaoArredondado(
                    "⚙ Config. E-mail", new Color(50, 60, 80), new Color(67, 56, 202), 8);
            btnEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            btnEmail.setAlignmentX(LEFT_ALIGNMENT);
            btnEmail.addActionListener(ev -> new ConfigEmailDialog(TelaPrincipal.this).setVisible(true));
            rodape.add(Box.createVerticalStrut(10));
            rodape.add(btnEmail);
        }
        rodape.add(Box.createVerticalStrut(8));
        rodape.add(btnSair);

        sidebar.add(rodape);
        return sidebar;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void ativarMenu(ItemMenu ativo) {
        for (ItemMenu m : new ItemMenu[]{
                menuClientes, menuFuncionarios, menuFornecedores,
                menuProdutos, menuPdv, menuMovimentacao,
                menuHistorico, menuRelEstoque, menuRelFinanceiro}) {
            m.setAtivo(false);
        }
        ativo.setAtivo(true);
    }

    private void verificarEstoqueAlerta() {
        try {
            List<Produto> alertas = new ProdutoService().listarAbaixoDoMinimo();
            if (alertas.isEmpty()) return;

            String[] cols = {"Produto", "Un.", "Estoque Atual", "Estoque Mín.", "Situação"};
            DefaultTableModel m = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            for (Produto p : alertas) {
                String sit = p.getEstoqueAtual() == 0 ? "Crítico" : "Atenção";
                m.addRow(new Object[]{
                        p.getNome(), p.getUnidade(),
                        String.format("%.2f", p.getEstoqueAtual()),
                        String.format("%.2f", p.getEstoqueMinimo()),
                        sit
                });
            }

            JTable tabela = new JTable(m);
            tabela.setRowHeight(38);
            tabela.setShowVerticalLines(false);
            tabela.setShowHorizontalLines(true);
            tabela.setGridColor(Tema.BORDA);
            tabela.setFont(Tema.FONTE_NORMAL);
            tabela.setForeground(Tema.TEXTO_ESCURO);
            tabela.setFillsViewportHeight(true);
            tabela.getTableHeader().setBackground(Tema.HEADER_TAB);
            tabela.getTableHeader().setForeground(Color.WHITE);
            tabela.getTableHeader().setFont(Tema.FONTE_HEADER);
            tabela.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                    super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                    setFont(getFont().deriveFont(Font.BOLD));
                    setForeground("Crítico".equals(v) ? Tema.PERIGO : Tema.AVISO);
                    setHorizontalAlignment(CENTER);
                    return this;
                }
            });

            JDialog dlg = new JDialog(this, "Alerta de Estoque Baixo", true);
            dlg.setSize(660, 360);
            dlg.setLocationRelativeTo(this);
            dlg.setLayout(new BorderLayout());

            JPanel topo = new JPanel(new BorderLayout());
            topo.setBackground(new Color(254, 243, 199));
            topo.setBorder(new EmptyBorder(14, 20, 14, 20));
            JLabel msg = new JLabel(
                    "  ⚠  " + alertas.size() + " produto(s) com estoque abaixo do mínimo");
            msg.setFont(Tema.FONTE_SUBTIT);
            msg.setForeground(new Color(146, 64, 14));
            topo.add(msg, BorderLayout.WEST);

            JScrollPane scroll = new JScrollPane(tabela);
            scroll.setBorder(BorderFactory.createEmptyBorder());

            BotaoArredondado btnOk = new BotaoArredondado(
                    "Entendido", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
            btnOk.setPreferredSize(new Dimension(140, 40));
            btnOk.addActionListener(e -> dlg.dispose());

            JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
            rodape.setBackground(Color.WHITE);
            rodape.add(btnOk);

            dlg.add(topo,   BorderLayout.NORTH);
            dlg.add(scroll, BorderLayout.CENTER);
            dlg.add(rodape, BorderLayout.SOUTH);
            dlg.getContentPane().setBackground(Color.WHITE);
            dlg.setVisible(true);
        } catch (Exception ignored) {}
    }

    private void atualizarBadges() {
        try {
            int n = new ProdutoService().contarAbaixoDoMinimo();
            menuProdutos.setBadge(n);
            menuRelEstoque.setBadge(n);
        } catch (Exception ignored) {}
    }

    // ── Controle de acesso ────────────────────────────────────────────────────

    private boolean temAcesso(String tela) {
        if ("Admin".equals(categoriaUsuario)) return true;
        Set<String> perms = PERMISSOES.get(categoriaUsuario);
        return perms != null && perms.contains(tela);
    }

    private void aplicarPermissoes() {
        ItemMenu[] menus = {
            menuClientes, menuFuncionarios, menuFornecedores, menuProdutos,
            menuPdv, menuMovimentacao, menuHistorico, menuRelEstoque, menuRelFinanceiro
        };
        String[] telas = {
            "clientes", "funcionarios", "fornecedores", "produtos",
            "pdv", "movimentacao", "historico", "relEstoque", "relFinanceiro"
        };
        String primeira = null;
        for (int i = 0; i < menus.length; i++) {
            boolean ok = temAcesso(telas[i]);
            menus[i].setVisible(ok);
            if (ok && primeira == null) primeira = telas[i];
        }
        if (primeira != null) navegarPara(primeira);
    }

    public void navegarPara(String tela) {
        ItemMenu menu = switch (tela) {
            case "clientes"      -> menuClientes;
            case "funcionarios"  -> menuFuncionarios;
            case "fornecedores"  -> menuFornecedores;
            case "produtos"      -> menuProdutos;
            case "pdv"           -> menuPdv;
            case "movimentacao"  -> menuMovimentacao;
            case "historico"     -> menuHistorico;
            case "relEstoque"    -> menuRelEstoque;
            case "relFinanceiro" -> menuRelFinanceiro;
            default -> null;
        };
        if (menu == null || !menu.isVisible()) return;
        ativarMenu(menu);
        cardLayout.show(contentArea, tela);
        switch (tela) {
            case "movimentacao"  -> movimentacaoPanel.carregar();
            case "historico"     -> historicoPanel.carregar();
            case "relEstoque"    -> { relEstoquePanel.carregar(); atualizarBadges(); }
            case "relFinanceiro" -> relFinanceiroPanel.carregar();
        }
    }

    private void registrarAtalhoBuscaRapida() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.CTRL_DOWN_MASK), "buscaRapida");
        getRootPane().getActionMap().put("buscaRapida", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { abrirBuscaRapida(); }
        });
    }

    private void abrirBuscaRapida() {
        List<String> permitidas = new ArrayList<>();
        if (!"Admin".equals(categoriaUsuario)) {
            Set<String> perms = PERMISSOES.get(categoriaUsuario);
            if (perms != null) permitidas.addAll(perms);
        }
        new BuscaRapidaDialog(this, this::navegarPara, permitidas).setVisible(true);
    }

    private JLabel secLabel(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(Tema.TEXTO_MUTED);
        l.setBorder(new EmptyBorder(0, 12, 8, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(255, 255, 255, 20));
        s.setMaximumSize(new Dimension(260, 1));
        return s;
    }

    // ── Item de menu clicável ─────────────────────────────────────────────────

    static class ItemMenu extends JPanel {
        private boolean  ativo;
        private final JLabel lbl;
        private final JLabel badge;

        ItemMenu(String texto, boolean ativo) {
            this.ativo = ativo;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setMaximumSize(new Dimension(260, 48));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            lbl = new JLabel(texto);
            lbl.setFont(Tema.FONTE_SIDEBAR);
            lbl.setForeground(ativo ? Tema.TEXTO_CLARO : Tema.TEXTO_MUTED);
            add(lbl, BorderLayout.CENTER);

            badge = new JLabel();
            badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
            badge.setForeground(Color.WHITE);
            badge.setBackground(new Color(239, 68, 68));
            badge.setOpaque(true);
            badge.setBorder(new EmptyBorder(2, 5, 2, 5));
            badge.setVisible(false);
            add(badge, BorderLayout.EAST);
        }

        void setAtivo(boolean a) {
            ativo = a;
            lbl.setForeground(a ? Tema.TEXTO_CLARO : Tema.TEXTO_MUTED);
            repaint();
        }

        void setBadge(int count) {
            if (count > 0) {
                badge.setText(String.valueOf(count));
                badge.setVisible(true);
            } else {
                badge.setVisible(false);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (ativo) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(99, 102, 241, 40));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Tema.PRIMARIA);
                g2.fillRoundRect(0, 6, 3, getHeight() - 12, 3, 3);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
