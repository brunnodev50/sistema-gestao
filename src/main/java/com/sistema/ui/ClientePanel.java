package com.sistema.ui;

import com.sistema.model.Cliente;
import com.sistema.service.ClienteService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ClientePanel extends JPanel {

    private static final int COL_STATUS = 7;
    private static final int COL_ACOES  = 8;

    private final ClienteService service = new ClienteService();
    private DefaultTableModel modelo;
    private JTable tabela;
    private CampoTexto campoBusca;

    public ClientePanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BG_CONTEUDO);
        add(criarTopBar(), BorderLayout.NORTH);
        add(criarCorpo(),  BorderLayout.CENTER);
        recarregarTabela(service.listarTodos());
    }

    // ── Top bar ──────────────────────────────────────────────────────────────

    private JPanel criarTopBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Tema.BG_CONTEUDO);
        bar.setBorder(new EmptyBorder(24, 28, 16, 28));

        JLabel titulo = new JLabel("Clientes");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        campoBusca = new CampoTexto("Buscar por nome ou documento…", 20);
        campoBusca.setPreferredSize(new Dimension(300, 44));
        campoBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });

        BotaoArredondado btnNovo = new BotaoArredondado(
                "+ Novo Cliente", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);
        btnNovo.setPreferredSize(new Dimension(170, 44));
        btnNovo.addActionListener(e -> abrirFormulario(null));

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);
        direita.add(campoBusca);
        direita.add(btnNovo);

        bar.add(titulo,  BorderLayout.WEST);
        bar.add(direita, BorderLayout.EAST);
        return bar;
    }

    // ── Tabela ───────────────────────────────────────────────────────────────

    private JPanel criarCorpo() {
        String[] colunas = {"ID", "Tipo", "Nome / Razão Social", "Documento",
                            "E-mail", "Tel. Fixo", "Celular", "Status", "Ações"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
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

        int[] larguras = {50, 65, 175, 150, 175, 120, 120, 85, 110};
        for (int i = 0; i < larguras.length; i++)
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.getColumnModel().getColumn(1).setMaxWidth(75);
        tabela.getColumnModel().getColumn(COL_STATUS).setMaxWidth(90);
        tabela.getColumnModel().getColumn(COL_ACOES).setMaxWidth(110);

        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(0).setCellRenderer(centro);
        tabela.getColumnModel().getColumn(1).setCellRenderer(centro);

        tabela.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                boolean ativo = "Ativo".equals(v);
                l.setForeground(ativo ? new Color(22, 163, 74) : new Color(156, 163, 175));
                return l;
            }
        });
        tabela.getColumnModel().getColumn(COL_ACOES).setCellRenderer(new RenderBotoes());
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = tabela.columnAtPoint(e.getPoint());
                int row = tabela.rowAtPoint(e.getPoint());
                if (col == COL_ACOES && row >= 0) {
                    Rectangle rect = tabela.getCellRect(row, col, false);
                    clicouAcao(e.getX() - rect.x, row);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Tema.BG_CONTEUDO);
        painel.setBorder(new EmptyBorder(0, 28, 28, 28));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        card.add(scroll, BorderLayout.CENTER);

        painel.add(card, BorderLayout.CENTER);
        return painel;
    }

    // ── Ações da tabela ──────────────────────────────────────────────────────

    private void clicouAcao(int xNaCelula, int row) {
        int id = (int) modelo.getValueAt(row, 0);
        service.buscarPorId(id).ifPresent(this::abrirFormulario);
    }

    // ── Formulário ───────────────────────────────────────────────────────────

    private void abrirFormulario(Cliente edit) {
        boolean novo = edit == null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                novo ? "Novo Cliente" : "Editar Cliente", true);
        dialog.setSize(560, 800);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new EmptyBorder(28, 32, 28, 32));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx   = 0;
        c.fill    = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        // ── Título
        JLabel titulo = new JLabel(novo ? "Cadastrar Cliente" : "Editar Cliente");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        // ── Tipo de pessoa
        JRadioButton rbCpf  = new JRadioButton("Pessoa Física (CPF)");
        JRadioButton rbCnpj = new JRadioButton("Pessoa Jurídica (CNPJ)");
        estilizarRadio(rbCpf);
        estilizarRadio(rbCnpj);
        ButtonGroup bgTipo = new ButtonGroup();
        bgTipo.add(rbCpf);
        bgTipo.add(rbCnpj);
        rbCpf.setSelected(true);

        JPanel tipoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tipoPanel.setOpaque(false);
        tipoPanel.add(rbCpf);
        tipoPanel.add(Box.createHorizontalStrut(20));
        tipoPanel.add(rbCnpj);

        // ── Nome / Razão Social
        JLabel lblNome = rotulo("Nome *");
        CampoTexto fNome = new CampoTexto("Nome completo", 20);

        // ── Documento
        JLabel lblDoc = rotulo("CPF *");
        CampoTexto fDoc = new CampoTexto("000.000.000-00", 20);
        MascaraCampo mascaraDoc = new MascaraCampo(MascaraCampo.CPF, fDoc);

        // ── IE (CNPJ apenas)
        JLabel lblIe = rotulo("IE — Inscrição Estadual");
        CampoTexto fIe = new CampoTexto("Inscrição Estadual (opcional)", 20);
        lblIe.setVisible(false);
        fIe.setVisible(false);

        // ── E-mail
        JLabel lblEmail = rotulo("E-mail");
        CampoTexto fEmail = new CampoTexto("email@exemplo.com", 20);

        // ── Separador
        JSeparator sep = new JSeparator();
        sep.setForeground(Tema.BORDA);

        JLabel lblContato = rotulo("Contato");
        lblContato.setForeground(Tema.PRIMARIA);

        // ── Tel. Fixo + WhatsApp
        JLabel lblFixo = rotulo("Telefone Fixo");
        CampoTexto fFixo = new CampoTexto("(00) 0000-0000", 20);
        new MascaraCampo(MascaraCampo.FIXO, fFixo);
        JCheckBox chkFixoWpp = checkWhatsApp();
        JPanel painelFixo = painelTelefone(fFixo, chkFixoWpp);

        // ── Celular + WhatsApp
        JLabel lblCelular = rotulo("Celular");
        CampoTexto fCelular = new CampoTexto("(00) 00000-0000", 20);
        new MascaraCampo(MascaraCampo.CELULAR, fCelular);
        JCheckBox chkCelWpp = checkWhatsApp();
        JPanel painelCelular = painelTelefone(fCelular, chkCelWpp);

        // ── Status
        JLabel lblStatus = rotulo("Status");
        JRadioButton rbAtivo   = new JRadioButton("Ativo");
        JRadioButton rbInativo = new JRadioButton("Inativo");
        estilizarRadio(rbAtivo);
        estilizarRadio(rbInativo);
        rbAtivo.setForeground(new Color(22, 163, 74));
        rbInativo.setForeground(new Color(156, 163, 175));
        ButtonGroup bgStatus = new ButtonGroup();
        bgStatus.add(rbAtivo);
        bgStatus.add(rbInativo);
        rbAtivo.setSelected(true);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusPanel.setOpaque(false);
        statusPanel.add(rbAtivo);
        statusPanel.add(Box.createHorizontalStrut(20));
        statusPanel.add(rbInativo);

        // ── Observação
        JLabel lblObs = rotulo("Observação");
        JTextArea fObs = new JTextArea(4, 20);
        fObs.setFont(Tema.FONTE_NORMAL);
        fObs.setLineWrap(true);
        fObs.setWrapStyleWord(true);
        fObs.setBorder(new EmptyBorder(8, 12, 8, 12));
        JScrollPane obsScroll = new JScrollPane(fObs);
        obsScroll.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        obsScroll.setPreferredSize(new Dimension(0, 100));

        // ── Botão salvar
        BotaoArredondado btnSalvar = new BotaoArredondado(
                novo ? "Cadastrar" : "Salvar Alterações", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);

        // ── Preencher campos ao editar
        if (!novo) {
            if ("CNPJ".equals(edit.getTipo())) {
                rbCnpj.setSelected(true);
                lblNome.setText("Razão Social *");
                lblDoc.setText("CNPJ *");
                mascaraDoc.setMascara(MascaraCampo.CNPJ);
                lblIe.setVisible(true);
                fIe.setVisible(true);
            }
            fNome.setText(edit.getNome());
            fDoc.setText(edit.getDocumento());
            fIe.setText(edit.getIe());
            fEmail.setText(edit.getEmail());
            fFixo.setText(edit.getTelFixo());
            chkFixoWpp.setSelected(edit.isTelFixoWhatsapp());
            fCelular.setText(edit.getCelular());
            chkCelWpp.setSelected(edit.isCelularWhatsapp());
            if ("Inativo".equals(edit.getStatus())) rbInativo.setSelected(true);
            fObs.setText(edit.getObservacao());
        }

        // ── Listeners de tipo
        rbCpf.addActionListener(e -> {
            lblNome.setText("Nome *");
            lblDoc.setText("CPF *");
            mascaraDoc.setMascara(MascaraCampo.CPF);
            lblIe.setVisible(false);
            fIe.setVisible(false);
            painel.revalidate();
            painel.repaint();
        });
        rbCnpj.addActionListener(e -> {
            lblNome.setText("Razão Social *");
            lblDoc.setText("CNPJ *");
            mascaraDoc.setMascara(MascaraCampo.CNPJ);
            lblIe.setVisible(true);
            fIe.setVisible(true);
            painel.revalidate();
            painel.repaint();
        });

        // ── Salvar
        btnSalvar.addActionListener(e -> {
            String tipo   = rbCpf.isSelected() ? "CPF" : "CNPJ";
            String nome   = fNome.getText().trim();
            String doc    = fDoc.getText().trim();
            String ie     = fIe.getText().trim();
            String email  = fEmail.getText().trim();
            String fixo   = fFixo.getText().trim();
            String cel    = fCelular.getText().trim();
            String status = rbAtivo.isSelected() ? "Ativo" : "Inativo";
            String obs    = fObs.getText().trim();

            if (nome.isEmpty() || doc.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Nome e documento são obrigatórios.", "Atenção",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (novo)
                service.cadastrar(tipo, nome, doc, ie, email, fixo, chkFixoWpp.isSelected(),
                        cel, chkCelWpp.isSelected(), status, obs);
            else
                service.atualizar(edit.getId(), tipo, nome, doc, ie, email, fixo,
                        chkFixoWpp.isSelected(), cel, chkCelWpp.isSelected(), status, obs);

            recarregarTabela(service.listarTodos());
            dialog.dispose();
        });

        // ── Layout
        int row = 0;
        c.gridy = row++; c.insets = ins(0, 0, 18, 0); c.ipady = 0;  painel.add(titulo,       c);
        c.gridy = row++; c.insets = ins(0, 0, 20, 0);               painel.add(tipoPanel,    c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0);               painel.add(lblNome,      c);
        c.gridy = row++; c.insets = ins(0, 0, 14, 0); c.ipady = 6;  painel.add(fNome,        c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0); c.ipady = 0;  painel.add(lblDoc,       c);
        c.gridy = row++; c.insets = ins(0, 0, 14, 0); c.ipady = 6;  painel.add(fDoc,         c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0); c.ipady = 0;  painel.add(lblIe,        c);
        c.gridy = row++; c.insets = ins(0, 0, 14, 0); c.ipady = 6;  painel.add(fIe,          c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0); c.ipady = 0;  painel.add(lblEmail,     c);
        c.gridy = row++; c.insets = ins(0, 0, 16, 0); c.ipady = 6;  painel.add(fEmail,       c);
        c.gridy = row++; c.insets = ins(4, 0, 12, 0); c.ipady = 0;  painel.add(sep,          c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0);               painel.add(lblContato,   c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0);               painel.add(lblFixo,      c);
        c.gridy = row++; c.insets = ins(0, 0, 14, 0); c.ipady = 6;  painel.add(painelFixo,   c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0); c.ipady = 0;  painel.add(lblCelular,   c);
        c.gridy = row++; c.insets = ins(0, 0, 16, 0); c.ipady = 6;  painel.add(painelCelular,c);
        c.gridy = row++; c.insets = ins(4, 0, 12, 0); c.ipady = 0;  painel.add(new JSeparator(), c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0);               painel.add(lblStatus,    c);
        c.gridy = row++; c.insets = ins(0, 0, 16, 0);               painel.add(statusPanel,  c);
        c.gridy = row++; c.insets = ins(0, 0,  4, 0);               painel.add(lblObs,       c);
        c.gridy = row++; c.insets = ins(0, 0, 24, 0); c.ipady = 0;  painel.add(obsScroll,    c);
        c.gridy = row;   c.insets = ins(0, 0,  0, 0); c.ipady = 10; painel.add(btnSalvar,    c);

        JScrollPane scroll = new JScrollPane(painel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        dialog.setContentPane(scroll);
        dialog.setVisible(true);
    }

    // ── Helpers de formulário ─────────────────────────────────────────────────

    private JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_SUBTIT);
        l.setForeground(Tema.TEXTO_ESCURO);
        return l;
    }

    private void estilizarRadio(JRadioButton rb) {
        rb.setFont(Tema.FONTE_NORMAL);
        rb.setOpaque(false);
        rb.setForeground(Tema.TEXTO_ESCURO);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JCheckBox checkWhatsApp() {
        JCheckBox chk = new JCheckBox("WhatsApp");
        chk.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chk.setOpaque(false);
        chk.setForeground(new Color(37, 211, 102));
        chk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return chk;
    }

    private JPanel painelTelefone(JTextField campo, JCheckBox chk) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.add(campo, BorderLayout.CENTER);
        p.add(chk,   BorderLayout.EAST);
        return p;
    }

    private Insets ins(int t, int l, int b, int r) {
        return new Insets(t, l, b, r);
    }

    // ── Filtro e tabela ───────────────────────────────────────────────────────

    private void filtrar() {
        String termo = campoBusca.getText().trim().toLowerCase();
        List<Cliente> todos = service.listarTodos();
        if (termo.isEmpty()) { recarregarTabela(todos); return; }
        recarregarTabela(todos.stream()
                .filter(c -> c.getNome().toLowerCase().contains(termo)
                          || c.getDocumento().contains(termo))
                .toList());
    }

    private void recarregarTabela(List<Cliente> lista) {
        modelo.setRowCount(0);
        for (Cliente c : lista) {
            String fixo = c.getTelFixo();
            String cel  = c.getCelular();
            modelo.addRow(new Object[]{
                    c.getId(), c.getTipo(), c.getNome(), c.getDocumento(),
                    c.getEmail(), fixo, cel, c.getStatus(), ""});
        }
    }

    // ── Renderer dos botões na tabela ─────────────────────────────────────────

    private static class RenderBotoes extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 10));
            p.setBackground(sel ? Tema.SELECAO : Color.WHITE);
            p.add(botao("Editar", Tema.ATUALIZAR));
            return p;
        }

        private JButton botao(String texto, Color cor) {
            JButton b = new JButton(texto);
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setForeground(Color.WHITE);
            b.setBackground(cor);
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(72, 32));
            return b;
        }
    }
}
