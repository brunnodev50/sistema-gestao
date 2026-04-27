package com.sistema.ui;

import com.sistema.service.ClienteService;
import com.sistema.service.ProdutoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

public class BuscaRapidaDialog extends JDialog {

    private static final String[][] MODULOS = {
        {"Clientes",         "clientes"},
        {"Funcionários",     "funcionarios"},
        {"Fornecedores",     "fornecedores"},
        {"Produtos",         "produtos"},
        {"PDV — Vendas",     "pdv"},
        {"Mov. Estoque",     "movimentacao"},
        {"Histórico Vendas", "historico"},
        {"Est. Estoque",     "relEstoque"},
        {"Financeiro",       "relFinanceiro"},
    };

    private final Consumer<String>  callback;
    private final List<String>      telasPermitidas;
    private final ProdutoService    produtoService = new ProdutoService();
    private final ClienteService    clienteService = new ClienteService();

    private JTextField              campoBusca;
    private DefaultListModel<Res>   listModel;
    private JList<Res>              lista;

    public BuscaRapidaDialog(JFrame parent, Consumer<String> callback, List<String> telasPermitidas) {
        super(parent, "Busca Rápida  —  Ctrl+K", true);
        this.callback        = callback;
        this.telasPermitidas = telasPermitidas;

        setSize(580, 440);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // ── Topo: campo de busca ──────────────────────────────────────────────
        JPanel topo = new JPanel(new BorderLayout(0, 6));
        topo.setBackground(Color.WHITE);
        topo.setBorder(new EmptyBorder(16, 16, 8, 16));

        campoBusca = new JTextField();
        campoBusca.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        campoBusca.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.PRIMARIA, 2, true),
                new EmptyBorder(8, 12, 8, 12)));
        campoBusca.setPreferredSize(new Dimension(0, 48));

        JLabel hint = new JLabel("  Busque módulos, clientes ou produtos…");
        hint.setFont(Tema.FONTE_NORMAL);
        hint.setForeground(Tema.TEXTO_MUTED);

        topo.add(campoBusca, BorderLayout.CENTER);
        topo.add(hint,       BorderLayout.SOUTH);

        // ── Lista de resultados ───────────────────────────────────────────────
        listModel = new DefaultListModel<>();
        lista     = new JList<>(listModel);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFixedCellHeight(48);
        lista.setCellRenderer(new ResCellRenderer());
        lista.setBackground(Color.WHITE);
        lista.setSelectionBackground(Tema.SELECAO);

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA));

        // ── Rodapé ────────────────────────────────────────────────────────────
        JLabel atalhos = new JLabel("  ↑↓ navegar    Enter selecionar    Esc fechar");
        atalhos.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        atalhos.setForeground(Tema.TEXTO_MUTED);
        atalhos.setBackground(new Color(248, 248, 252));
        atalhos.setOpaque(true);
        atalhos.setBorder(new EmptyBorder(6, 12, 8, 12));

        add(topo,    BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
        add(atalhos, BorderLayout.SOUTH);

        // ── Listeners ─────────────────────────────────────────────────────────
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { atualizar(); }
            public void removeUpdate(DocumentEvent e)  { atualizar(); }
            public void changedUpdate(DocumentEvent e) { atualizar(); }
        });

        campoBusca.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_DOWN -> {
                        if (listModel.size() > 0) {
                            lista.setSelectedIndex(
                                    Math.min(lista.getSelectedIndex() + 1, listModel.size() - 1));
                            lista.requestFocus();
                        }
                    }
                    case KeyEvent.VK_ENTER  -> selecionar();
                    case KeyEvent.VK_ESCAPE -> dispose();
                }
            }
        });

        lista.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ENTER  -> selecionar();
                    case KeyEvent.VK_ESCAPE -> dispose();
                    case KeyEvent.VK_UP -> {
                        if (lista.getSelectedIndex() == 0) {
                            campoBusca.requestFocus();
                        }
                    }
                }
            }
        });

        lista.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 1 && lista.getSelectedIndex() >= 0) selecionar();
            }
        });

        atualizar();
        SwingUtilities.invokeLater(() -> campoBusca.requestFocusInWindow());
    }

    // ── Lógica ────────────────────────────────────────────────────────────────

    private void atualizar() {
        String q = campoBusca.getText().trim().toLowerCase();
        listModel.clear();

        for (String[] m : MODULOS) {
            if (!telasPermitidas.isEmpty() && !telasPermitidas.contains(m[1])) continue;
            if (q.isEmpty() || m[0].toLowerCase().contains(q))
                listModel.addElement(new Res(m[0], "Módulo", m[1]));
        }

        if (!q.isEmpty()) {
            try {
                clienteService.listarTodos().stream()
                        .filter(c -> c.getNome().toLowerCase().contains(q))
                        .limit(5)
                        .forEach(c -> listModel.addElement(new Res(c.getNome(), "Cliente", "clientes")));
            } catch (Exception ignored) {}

            try {
                produtoService.listarTodos().stream()
                        .filter(p -> p.getNome().toLowerCase().contains(q)
                                  || p.getCodigo().toLowerCase().contains(q))
                        .limit(5)
                        .forEach(p -> listModel.addElement(new Res(p.getNome(), "Produto", "produtos")));
            } catch (Exception ignored) {}
        }

        if (listModel.size() > 0) lista.setSelectedIndex(0);
    }

    private void selecionar() {
        Res r = lista.getSelectedValue();
        if (r == null && listModel.size() > 0) r = listModel.get(0);
        if (r != null) {
            dispose();
            callback.accept(r.tela);
        }
    }

    // ── Modelo de resultado ───────────────────────────────────────────────────

    static class Res {
        final String label;
        final String tipo;
        final String tela;
        Res(String label, String tipo, String tela) {
            this.label = label; this.tipo = tipo; this.tela = tela;
        }
    }

    // ── Renderer ─────────────────────────────────────────────────────────────

    static class ResCellRenderer implements ListCellRenderer<Res> {
        private static final Color BG_MOD = new Color(237, 233, 254), FG_MOD = new Color(109,  40, 217);
        private static final Color BG_CLI = new Color(220, 252, 231), FG_CLI = new Color( 22, 101,  52);
        private static final Color BG_PRO = new Color(219, 234, 254), FG_PRO = new Color( 30,  64, 175);

        @Override
        public Component getListCellRendererComponent(
                JList<? extends Res> list, Res r, int index,
                boolean isSelected, boolean cellHasFocus) {

            JPanel p = new JPanel(new BorderLayout(12, 0));
            p.setBorder(new EmptyBorder(6, 16, 6, 16));
            p.setBackground(isSelected ? Tema.SELECAO : Color.WHITE);

            JLabel nome = new JLabel(r.label);
            nome.setFont(isSelected
                    ? Tema.FONTE_SUBTIT.deriveFont(Font.BOLD)
                    : Tema.FONTE_SUBTIT);
            nome.setForeground(Tema.TEXTO_ESCURO);

            JLabel tag = new JLabel(r.tipo);
            tag.setFont(new Font("Segoe UI", Font.BOLD, 10));
            tag.setOpaque(true);
            tag.setBorder(new EmptyBorder(2, 6, 2, 6));
            switch (r.tipo) {
                case "Módulo"  -> { tag.setBackground(BG_MOD); tag.setForeground(FG_MOD); }
                case "Cliente" -> { tag.setBackground(BG_CLI); tag.setForeground(FG_CLI); }
                default        -> { tag.setBackground(BG_PRO); tag.setForeground(FG_PRO); }
            }

            p.add(nome, BorderLayout.CENTER);
            p.add(tag,  BorderLayout.EAST);
            return p;
        }
    }
}
