package com.sistema.ui;

import com.sistema.model.Produto;
import com.sistema.service.ProdutoService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.util.List;

public class ProdutoPanel extends JPanel {

    private static final int COL_ID       = 0;
    private static final int COL_FOTO     = 1;
    private static final int COL_ESTOQUE  = 7;
    private static final int COL_EST_MIN  = 8;
    private static final int COL_STATUS   = 9;
    private static final int COL_ACOES    = 10;

    private final ProdutoService service = new ProdutoService();
    private DefaultTableModel modelo;
    private JTable tabela;
    private CampoTexto campoBusca;

    public ProdutoPanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BG_CONTEUDO);
        add(criarTopBar(), BorderLayout.NORTH);
        add(criarCorpo(),  BorderLayout.CENTER);
        recarregarTabela(service.listarTodos());
    }

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Tema.BG_CONTEUDO);
        bar.setBorder(new EmptyBorder(24, 28, 16, 28));

        JLabel titulo = new JLabel("Produtos & Estoque");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        campoBusca = new CampoTexto("Buscar por código ou nome…", 20);
        campoBusca.setPreferredSize(new Dimension(300, 44));
        campoBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });

        BotaoArredondado btnNovo = new BotaoArredondado(
                "+ Novo Produto", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);
        btnNovo.setPreferredSize(new Dimension(160, 44));
        btnNovo.addActionListener(e -> abrirFormulario(null));

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);
        direita.add(campoBusca);
        direita.add(btnNovo);

        bar.add(titulo,  BorderLayout.WEST);
        bar.add(direita, BorderLayout.EAST);
        return bar;
    }

    private JPanel criarCorpo() {
        String[] colunas = {"ID", "Foto", "Código", "Nome", "Categoria", "Un.", "Preço Venda",
                            "Estoque", "Est. Mín", "Status", "Ações"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == COL_FOTO) return ImageIcon.class;
                return (c == COL_ESTOQUE || c == COL_EST_MIN) ? Double.class : Object.class;
            }
        };

        tabela = new JTable(modelo);
        tabela.setRowHeight(52);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(Tema.BORDA);
        tabela.setBackground(Color.WHITE);
        tabela.setSelectionBackground(Tema.SELECAO);
        tabela.setFont(Tema.FONTE_NORMAL);
        tabela.setForeground(Tema.TEXTO_ESCURO);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setFillsViewportHeight(true);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(Tema.HEADER_TAB);
        header.setForeground(Color.WHITE);
        header.setFont(Tema.FONTE_HEADER);
        header.setPreferredSize(new Dimension(0, 50));
        header.setReorderingAllowed(false);

        int[] w = {50, 58, 90, 190, 120, 55, 110, 80, 80, 80, 110};
        for (int i = 0; i < w.length; i++)
            tabela.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        tabela.getColumnModel().getColumn(COL_ID).setMaxWidth(55);
        tabela.getColumnModel().getColumn(COL_FOTO).setMaxWidth(58);
        tabela.getColumnModel().getColumn(COL_FOTO).setMinWidth(58);
        tabela.getColumnModel().getColumn(COL_STATUS).setMaxWidth(90);
        tabela.getColumnModel().getColumn(COL_ACOES).setMaxWidth(110);

        // Thumbnail renderer
        tabela.getColumnModel().getColumn(COL_FOTO).setCellRenderer(new DefaultTableCellRenderer() {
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

        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        for (int c : new int[]{COL_ID, 2, 5}) // ID, Código, Un.
            tabela.getColumnModel().getColumn(c).setCellRenderer(centro);

        // Preço Venda renderer
        tabela.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setHorizontalAlignment(SwingConstants.RIGHT);
                l.setBorder(new EmptyBorder(0, 0, 0, 12));
                return l;
            }
        });

        // Estoque renderer — cor conforme nível
        tabela.getColumnModel().getColumn(COL_ESTOQUE).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                try {
                    double est    = Double.parseDouble(v.toString());
                    double estMin = (double) t.getModel().getValueAt(r, COL_EST_MIN);
                    if (est <= 0)       l.setForeground(new Color(239, 68, 68));
                    else if (est <= estMin) l.setForeground(new Color(245, 158, 11));
                    else                l.setForeground(new Color(22, 163, 74));
                } catch (Exception ignored) {}
                return l;
            }
        });

        // Status renderer
        tabela.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setForeground("Ativo".equals(v) ? new Color(22, 163, 74) : new Color(156, 163, 175));
                return l;
            }
        });

        tabela.getColumnModel().getColumn(COL_ACOES).setCellRenderer(new RenderBotoes());
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = tabela.columnAtPoint(e.getPoint());
                int row = tabela.rowAtPoint(e.getPoint());
                if (col == COL_ACOES && row >= 0)
                    service.buscarPorId((int) modelo.getValueAt(row, COL_ID))
                           .ifPresent(ProdutoPanel.this::abrirFormulario);
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        card.add(scroll, BorderLayout.CENTER);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Tema.BG_CONTEUDO);
        painel.setBorder(new EmptyBorder(0, 28, 28, 28));
        painel.add(card, BorderLayout.CENTER);
        return painel;
    }

    private void abrirFormulario(Produto edit) {
        boolean novo = edit == null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                novo ? "Novo Produto" : "Editar Produto", true);
        dialog.setSize(520, 750);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new EmptyBorder(28, 32, 28, 32));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;

        JLabel titulo = new JLabel(novo ? "Cadastrar Produto" : "Editar Produto");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        // Campos
        CampoTexto fCodigo    = new CampoTexto("Código / SKU (opcional)", 20);
        CampoTexto fNome      = new CampoTexto("Nome do produto *", 20);
        String[] categorias = {
            "", "Alimentos",
            "Bebidas Alcoólicas", "Bebidas Não Alcoólicas",
            "Laticínios", "Frios & Embutidos",
            "Carnes & Aves", "Hortifruti",
            "Padaria & Confeitaria", "Congelados", "Mercearia",
            "Higiene Pessoal", "Limpeza & Conservação",
            "Cosméticos & Perfumaria", "Medicamentos", "Suplementos",
            "Vestuário", "Calçados", "Acessórios",
            "Eletrodomésticos", "Eletrônicos",
            "Informática", "Celulares & Tablets",
            "Ferramentas", "Materiais de Construção",
            "Móveis", "Decoração",
            "Papelaria & Escritório", "Brinquedos & Games",
            "Esporte & Lazer", "Automotivo",
            "Agropecuária", "Sementes & Mudas",
            "Fertilizantes & Defensivos", "Pet Shop",
            "Serviços", "Outros"
        };
        JComboBox<String> cbCategoria = new JComboBox<>(categorias);
        cbCategoria.setEditable(true);
        cbCategoria.setFont(Tema.FONTE_NORMAL);
        cbCategoria.setBackground(Color.WHITE);

        String[] unidades = {"UN", "KG", "L", "CX", "PC", "M", "HR", "PAR"};
        JComboBox<String> cbUnidade = new JComboBox<>(unidades);
        cbUnidade.setFont(Tema.FONTE_NORMAL);
        cbUnidade.setBackground(Color.WHITE);

        JTextArea fDesc = new JTextArea(3, 20);
        fDesc.setFont(Tema.FONTE_NORMAL);
        fDesc.setLineWrap(true);
        fDesc.setWrapStyleWord(true);
        fDesc.setBorder(new EmptyBorder(8, 12, 8, 12));
        JScrollPane descScroll = new JScrollPane(fDesc);
        descScroll.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        descScroll.setPreferredSize(new Dimension(0, 80));

        CampoTexto fPrecoCusto  = new CampoTexto("0,00", 20);
        CampoTexto fPrecoVenda  = new CampoTexto("0,00 *", 20);
        CampoTexto fEstAtual    = new CampoTexto("0", 20);
        CampoTexto fEstMinimo   = new CampoTexto("0", 20);

        JRadioButton rbAtivo   = new JRadioButton("Ativo");
        JRadioButton rbInativo = new JRadioButton("Inativo");
        estilizarRadio(rbAtivo);   estilizarRadio(rbInativo);
        rbAtivo.setForeground(new Color(22, 163, 74));
        rbInativo.setForeground(new Color(156, 163, 175));
        ButtonGroup bgStatus = new ButtonGroup();
        bgStatus.add(rbAtivo); bgStatus.add(rbInativo);
        rbAtivo.setSelected(true);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusPanel.setOpaque(false);
        statusPanel.add(rbAtivo);
        statusPanel.add(Box.createHorizontalStrut(20));
        statusPanel.add(rbInativo);

        BotaoArredondado btnSalvar = new BotaoArredondado(
                novo ? "Cadastrar" : "Salvar Alterações", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);

        if (!novo) {
            fCodigo.setText(edit.getCodigo());
            fNome.setText(edit.getNome());
            cbCategoria.setSelectedItem(edit.getCategoria());
            cbUnidade.setSelectedItem(edit.getUnidade());
            fDesc.setText(edit.getDescricao());
            fPrecoCusto.setText(String.format("%.2f", edit.getPrecoCusto()).replace(".", ","));
            fPrecoVenda.setText(String.format("%.2f", edit.getPrecoVenda()).replace(".", ","));
            fEstAtual.setText(String.format("%.2f", edit.getEstoqueAtual()).replace(".", ","));
            fEstMinimo.setText(String.format("%.2f", edit.getEstoqueMinimo()).replace(".", ","));
            if ("Inativo".equals(edit.getStatus())) rbInativo.setSelected(true);
        }

        // ── Imagem ──────────────────────────────────────────────────────────
        final byte[][] imagemHolder = {edit != null ? edit.getImagem() : null};

        JLabel lblFoto = new JLabel("", SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(160, 160));
        lblFoto.setMinimumSize(new Dimension(160, 160));
        lblFoto.setBackground(new Color(245, 245, 250));
        lblFoto.setOpaque(true);
        lblFoto.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        lblFoto.setFont(Tema.FONTE_NORMAL);
        lblFoto.setForeground(Tema.TEXTO_MUTED);
        mostrarImagem(lblFoto, imagemHolder[0]);

        BotaoArredondado btnEscolher = new BotaoArredondado(
                "Escolher Imagem", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        btnEscolher.setPreferredSize(new Dimension(148, 34));
        BotaoArredondado btnRemImg = new BotaoArredondado(
                "Remover", new Color(100, 100, 120), new Color(80, 80, 100), 8);
        btnRemImg.setPreferredSize(new Dimension(96, 34));

        btnEscolher.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Selecionar Imagem do Produto");
            fc.setFileFilter(new FileNameExtensionFilter(
                    "Imagens (JPG, PNG, GIF, BMP)", "jpg", "jpeg", "png", "gif", "bmp"));
            if (fc.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                try {
                    byte[] raw = Files.readAllBytes(fc.getSelectedFile().toPath());
                    imagemHolder[0] = prepararImagem(raw);
                    mostrarImagem(lblFoto, imagemHolder[0]);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Erro ao carregar imagem:\n" + ex.getMessage(),
                            "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        btnRemImg.addActionListener(ev -> { imagemHolder[0] = null; mostrarImagem(lblFoto, null); });

        JPanel btnsFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        btnsFoto.setOpaque(false);
        btnsFoto.add(btnEscolher);
        btnsFoto.add(Box.createHorizontalStrut(8));
        btnsFoto.add(btnRemImg);

        JPanel imagemPanel = new JPanel(new BorderLayout());
        imagemPanel.setOpaque(false);
        imagemPanel.add(lblFoto,  BorderLayout.CENTER);
        imagemPanel.add(btnsFoto, BorderLayout.SOUTH);

        // ── Salvar ──────────────────────────────────────────────────────────
        btnSalvar.addActionListener(e -> {
            String nome      = fNome.getText().trim();
            String codigo    = fCodigo.getText().trim();
            String categoria = cbCategoria.getSelectedItem() != null
                    ? cbCategoria.getSelectedItem().toString().trim() : "";
            String unidade   = (String) cbUnidade.getSelectedItem();
            String desc      = fDesc.getText().trim();
            String status    = rbAtivo.isSelected() ? "Ativo" : "Inativo";
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nome é obrigatório.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double precoCusto, precoVenda, estAtual, estMin;
            try {
                precoCusto = Double.parseDouble(fPrecoCusto.getText().replace(",", ".").trim());
                precoVenda = Double.parseDouble(fPrecoVenda.getText().replace(",", ".").trim());
                estAtual   = Double.parseDouble(fEstAtual.getText().replace(",", ".").trim());
                estMin     = Double.parseDouble(fEstMinimo.getText().replace(",", ".").trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Valores numéricos inválidos.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (novo) service.cadastrar(codigo, nome, desc, categoria, unidade,
                                        precoCusto, precoVenda, estAtual, estMin, status, imagemHolder[0]);
            else      service.atualizar(edit.getId(), codigo, nome, desc, categoria, unidade,
                                        precoCusto, precoVenda, estAtual, estMin, status, imagemHolder[0]);
            recarregarTabela(service.listarTodos());
            dialog.dispose();
        });

        int row = 0;
        c.gridy = row++; c.insets = ins(0,0,18,0); c.ipady=0;  painel.add(titulo,          c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(rotulo("Código"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fCodigo,          c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(rotulo("Nome *"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fNome,            c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(rotulo("Categoria"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(cbCategoria,      c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(rotulo("Unidade"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=4;  painel.add(cbUnidade,        c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(rotulo("Descrição"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0);             painel.add(descScroll,       c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0; painel.add(rotulo("Imagem do Produto"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0);             painel.add(imagemPanel,      c);
        c.gridy = row++; c.insets = ins(4,0,12,0);             painel.add(sep(),            c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(rotulo("Preço de Custo (R$)"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fPrecoCusto,      c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(rotulo("Preço de Venda (R$) *"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fPrecoVenda,      c);
        c.gridy = row++; c.insets = ins(4,0,12,0); c.ipady=0;  painel.add(sep(),            c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(rotulo("Estoque Atual"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fEstAtual,        c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(rotulo("Estoque Mínimo (alerta)"), c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fEstMinimo,       c);
        c.gridy = row++; c.insets = ins(4,0,12,0); c.ipady=0;  painel.add(sep(),            c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(rotulo("Status"), c);
        c.gridy = row++; c.insets = ins(0,0,20,0);             painel.add(statusPanel,      c);
        c.gridy = row;   c.insets = ins(0,0, 0,0); c.ipady=10; painel.add(btnSalvar,        c);

        JScrollPane scroll = new JScrollPane(painel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        dialog.setContentPane(scroll);
        dialog.setVisible(true);
    }

    private void filtrar() {
        String t = campoBusca.getText().trim().toLowerCase();
        List<Produto> todos = service.listarTodos();
        if (t.isEmpty()) { recarregarTabela(todos); return; }
        recarregarTabela(todos.stream()
                .filter(p -> p.getNome().toLowerCase().contains(t)
                          || p.getCodigo().toLowerCase().contains(t))
                .toList());
    }

    private void recarregarTabela(List<Produto> lista) {
        modelo.setRowCount(0);
        for (Produto p : lista) {
            modelo.addRow(new Object[]{
                p.getId(), criarThumb(p.getImagem(), 44),
                p.getCodigo(), p.getNome(), p.getCategoria(), p.getUnidade(),
                String.format("R$ %.2f", p.getPrecoVenda()).replace(".", ","),
                p.getEstoqueAtual(), p.getEstoqueMinimo(), p.getStatus(), ""});
        }
    }

    private JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_SUBTIT);
        l.setForeground(Tema.TEXTO_ESCURO);
        return l;
    }

    private JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(Tema.BORDA);
        return s;
    }

    private void estilizarRadio(JRadioButton rb) {
        rb.setFont(Tema.FONTE_NORMAL);
        rb.setOpaque(false);
        rb.setForeground(Tema.TEXTO_ESCURO);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private Insets ins(int t, int l, int b, int r) { return new Insets(t, l, b, r); }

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

    private static void mostrarImagem(JLabel label, byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            label.setIcon(null);
            label.setText("<html><center><font color='#9ca3af'>Sem imagem<br>Clique em Escolher</font></center></html>");
        } else {
            ImageIcon raw = new ImageIcon(bytes);
            int w = raw.getIconWidth(), h = raw.getIconHeight();
            double scale = Math.min(160.0 / w, 160.0 / h);
            label.setIcon(new ImageIcon(
                    raw.getImage().getScaledInstance((int)(w * scale), (int)(h * scale), Image.SCALE_SMOOTH)));
            label.setText(null);
        }
    }

    private static byte[] prepararImagem(byte[] original) {
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(original));
            if (img == null) return original;
            final int MAX = 400;
            int w = img.getWidth(), h = img.getHeight();
            int nw, nh;
            if (w <= MAX && h <= MAX) { nw = w; nh = h; }
            else { double s = (double) MAX / Math.max(w, h); nw = (int)(w*s); nh = (int)(h*s); }
            BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, 0, 0, nw, nh, null);
            g2.dispose();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(out, "jpg", baos);
            return baos.toByteArray();
        } catch (Exception e) { return original; }
    }

    private static class RenderBotoes extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 10));
            p.setBackground(sel ? Tema.SELECAO : Color.WHITE);
            JButton b = new JButton("Editar");
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setForeground(Color.WHITE);
            b.setBackground(Tema.ATUALIZAR);
            b.setOpaque(true); b.setBorderPainted(false); b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(72, 32));
            p.add(b);
            return p;
        }
    }
}
