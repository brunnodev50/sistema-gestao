package com.sistema.ui;

import com.sistema.model.Funcionario;
import com.sistema.service.FuncionarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class FuncionarioPanel extends JPanel {

    private static final int COL_STATUS = 6;
    private static final int COL_ACOES  = 7;

    private static final Color[] COR_CATEGORIA = {
        new Color(139, 92, 246),  // Admin   - roxo
        new Color(59, 130, 246),  // Gerente - azul
        new Color(34, 197, 94),   // Vendedor- verde
        new Color(245, 158, 11)   // Caixa   - laranja
    };
    private static final String[] CATEGORIAS = {"Admin", "Gerente", "Vendedor", "Caixa"};

    private final FuncionarioService service = new FuncionarioService();
    private DefaultTableModel modelo;
    private JTable tabela;
    private CampoTexto campoBusca;

    public FuncionarioPanel() {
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

        JLabel titulo = new JLabel("Funcionários");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        campoBusca = new CampoTexto("Buscar por nome ou matrícula…", 20);
        campoBusca.setPreferredSize(new Dimension(300, 44));
        campoBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });

        BotaoArredondado btnNovo = new BotaoArredondado(
                "+ Novo Funcionário", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);
        btnNovo.setPreferredSize(new Dimension(185, 44));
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
        String[] colunas = {"ID", "Nome", "Matrícula", "E-mail",
                            "Categoria", "Sexo", "Status", "Ações"};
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

        int[] larguras = {50, 220, 100, 220, 90, 80, 80, 110};
        for (int i = 0; i < larguras.length; i++)
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.getColumnModel().getColumn(COL_STATUS).setMaxWidth(90);
        tabela.getColumnModel().getColumn(COL_ACOES).setMaxWidth(110);

        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(0).setCellRenderer(centro);

        tabela.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String cat = v == null ? "" : v.toString();
                for (int i = 0; i < CATEGORIAS.length; i++) {
                    if (CATEGORIAS[i].equals(cat)) { l.setForeground(COR_CATEGORIA[i]); break; }
                }
                return l;
            }
        });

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
                if (col == COL_ACOES && row >= 0) {
                    int id = (int) modelo.getValueAt(row, 0);
                    service.buscarPorId(id).ifPresent(FuncionarioPanel.this::abrirFormulario);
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

    // ── Formulário ───────────────────────────────────────────────────────────

    private void abrirFormulario(Funcionario edit) {
        boolean novo = edit == null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                novo ? "Novo Funcionário" : "Editar Funcionário", true);
        dialog.setSize(560, 820);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new EmptyBorder(28, 32, 28, 32));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0;

        // ── Título
        JLabel titulo = new JLabel(novo ? "Cadastrar Funcionário" : "Editar Funcionário");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        // ── Tipo CPF/CNPJ
        JRadioButton rbCpf  = new JRadioButton("Pessoa Física (CPF)");
        JRadioButton rbCnpj = new JRadioButton("Pessoa Jurídica (CNPJ)");
        estilizarRadio(rbCpf); estilizarRadio(rbCnpj);
        ButtonGroup bgTipo = new ButtonGroup();
        bgTipo.add(rbCpf); bgTipo.add(rbCnpj);
        rbCpf.setSelected(true);
        JPanel tipoPanel = radioPanel(rbCpf, rbCnpj);

        // ── Dados pessoais
        JLabel lblNome = rotulo("Nome Completo *");
        CampoTexto fNome = new CampoTexto("Nome completo", 20);

        JLabel lblDoc = rotulo("CPF *");
        CampoTexto fDoc = new CampoTexto("000.000.000-00", 20);
        MascaraCampo mascaraDoc = new MascaraCampo(MascaraCampo.CPF, fDoc);

        JLabel lblIe = rotulo("IE — Inscrição Estadual");
        CampoTexto fIe = new CampoTexto("Inscrição Estadual (opcional)", 20);
        lblIe.setVisible(false); fIe.setVisible(false);

        JLabel lblMatricula = rotulo("Matrícula *");
        CampoTexto fMatricula = new CampoTexto("Ex: 0001", 20);

        JLabel lblEmail = rotulo("E-mail");
        CampoTexto fEmail = new CampoTexto("email@exemplo.com", 20);

        // ── Contato
        JLabel lblCelular = rotulo("Celular");
        CampoTexto fCelular = new CampoTexto("(00) 00000-0000", 20);
        new MascaraCampo(MascaraCampo.CELULAR, fCelular);
        JCheckBox chkCelWpp = checkWhatsApp();
        JPanel painelCelular = painelTelefone(fCelular, chkCelWpp);

        // ── Acesso ao sistema
        JLabel lblUsuario = rotulo("Usuário de Login *");
        CampoTexto fUsuario = new CampoTexto("Nome de usuário", 20);

        JLabel lblSenha = rotulo("Senha *");
        JPasswordField fSenha = new JPasswordField(20);
        fSenha.setFont(Tema.FONTE_CAMPO);
        fSenha.setOpaque(true);
        fSenha.setBackground(Color.WHITE);
        fSenha.setEchoChar('●');
        fSenha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                new EmptyBorder(8, 12, 8, 12)));

        // ── Categoria (2x2 grid)
        JLabel lblCategoria = rotulo("Categoria *");
        JRadioButton rbAdmin    = new JRadioButton("Admin");
        JRadioButton rbGerente  = new JRadioButton("Gerente");
        JRadioButton rbVendedor = new JRadioButton("Vendedor");
        JRadioButton rbCaixa    = new JRadioButton("Caixa");
        for (JRadioButton rb : new JRadioButton[]{rbAdmin, rbGerente, rbVendedor, rbCaixa}) {
            estilizarRadio(rb);
        }
        rbAdmin.setForeground(COR_CATEGORIA[0]);
        rbGerente.setForeground(COR_CATEGORIA[1]);
        rbVendedor.setForeground(COR_CATEGORIA[2]);
        rbCaixa.setForeground(COR_CATEGORIA[3]);
        ButtonGroup bgCat = new ButtonGroup();
        bgCat.add(rbAdmin); bgCat.add(rbGerente);
        bgCat.add(rbVendedor); bgCat.add(rbCaixa);
        rbVendedor.setSelected(true);

        JPanel catPanel = new JPanel(new GridLayout(2, 2, 16, 4));
        catPanel.setOpaque(false);
        catPanel.add(rbAdmin); catPanel.add(rbGerente);
        catPanel.add(rbVendedor); catPanel.add(rbCaixa);

        // ── Sexo
        JLabel lblSexo = rotulo("Sexo");
        JRadioButton rbMasc = new JRadioButton("Masculino");
        JRadioButton rbFem  = new JRadioButton("Feminino");
        estilizarRadio(rbMasc); estilizarRadio(rbFem);
        ButtonGroup bgSexo = new ButtonGroup();
        bgSexo.add(rbMasc); bgSexo.add(rbFem);
        rbMasc.setSelected(true);
        JPanel sexoPanel = radioPanel(rbMasc, rbFem);

        // ── Status
        JLabel lblStatus = rotulo("Status");
        JRadioButton rbAtivo   = new JRadioButton("Ativo");
        JRadioButton rbInativo = new JRadioButton("Inativo");
        estilizarRadio(rbAtivo); estilizarRadio(rbInativo);
        rbAtivo.setForeground(new Color(22, 163, 74));
        rbInativo.setForeground(new Color(156, 163, 175));
        ButtonGroup bgStatus = new ButtonGroup();
        bgStatus.add(rbAtivo); bgStatus.add(rbInativo);
        rbAtivo.setSelected(true);
        JPanel statusPanel = radioPanel(rbAtivo, rbInativo);

        // ── Botão salvar
        BotaoArredondado btnSalvar = new BotaoArredondado(
                novo ? "Cadastrar" : "Salvar Alterações", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);

        // ── Preencher ao editar
        if (!novo) {
            if ("CNPJ".equals(edit.getTipo())) {
                rbCnpj.setSelected(true);
                lblNome.setText("Razão Social *");
                lblDoc.setText("CNPJ *");
                mascaraDoc.setMascara(MascaraCampo.CNPJ);
                lblIe.setVisible(true); fIe.setVisible(true);
            }
            fNome.setText(edit.getNome());
            fDoc.setText(edit.getDocumento());
            fIe.setText(edit.getIe());
            fMatricula.setText(edit.getMatricula());
            fEmail.setText(edit.getEmail());
            fCelular.setText(edit.getCelular());
            chkCelWpp.setSelected(edit.isCelularWhatsapp());
            fUsuario.setText(edit.getLoginUsuario());
            fSenha.setText(edit.getLoginSenha());
            switch (edit.getCategoria()) {
                case "Admin"    -> rbAdmin.setSelected(true);
                case "Gerente"  -> rbGerente.setSelected(true);
                case "Vendedor" -> rbVendedor.setSelected(true);
                case "Caixa"    -> rbCaixa.setSelected(true);
            }
            if ("Feminino".equals(edit.getSexo())) rbFem.setSelected(true);
            if ("Inativo".equals(edit.getStatus())) rbInativo.setSelected(true);
        }

        // ── Listeners de tipo
        rbCpf.addActionListener(e -> {
            lblNome.setText("Nome Completo *"); lblDoc.setText("CPF *");
            mascaraDoc.setMascara(MascaraCampo.CPF);
            lblIe.setVisible(false); fIe.setVisible(false);
            painel.revalidate(); painel.repaint();
        });
        rbCnpj.addActionListener(e -> {
            lblNome.setText("Razão Social *"); lblDoc.setText("CNPJ *");
            mascaraDoc.setMascara(MascaraCampo.CNPJ);
            lblIe.setVisible(true); fIe.setVisible(true);
            painel.revalidate(); painel.repaint();
        });

        // ── Salvar
        btnSalvar.addActionListener(e -> {
            String tipo      = rbCpf.isSelected() ? "CPF" : "CNPJ";
            String nome      = fNome.getText().trim();
            String doc       = fDoc.getText().trim();
            String ie        = fIe.getText().trim();
            String matricula = fMatricula.getText().trim();
            String email     = fEmail.getText().trim();
            String cel       = fCelular.getText().trim();
            String usuario   = fUsuario.getText().trim();
            String senha     = new String(fSenha.getPassword()).trim();
            String categoria = rbAdmin.isSelected() ? "Admin"
                    : rbGerente.isSelected() ? "Gerente"
                    : rbCaixa.isSelected() ? "Caixa" : "Vendedor";
            String sexo      = rbMasc.isSelected() ? "Masculino" : "Feminino";
            String status    = rbAtivo.isSelected() ? "Ativo" : "Inativo";

            if (nome.isEmpty() || doc.isEmpty() || matricula.isEmpty()
                    || usuario.isEmpty() || senha.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Nome, documento, matrícula, usuário e senha são obrigatórios.",
                        "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (novo)
                service.cadastrar(tipo, nome, doc, ie, matricula, email, cel,
                        chkCelWpp.isSelected(), usuario, senha, categoria, sexo, status);
            else
                service.atualizar(edit.getId(), tipo, nome, doc, ie, matricula, email, cel,
                        chkCelWpp.isSelected(), usuario, senha, categoria, sexo, status);

            recarregarTabela(service.listarTodos());
            dialog.dispose();
        });

        // ── Layout
        int row = 0;
        c.gridy = row++; c.insets = ins(0,0,18,0); c.ipady=0;  painel.add(titulo,       c);
        c.gridy = row++; c.insets = ins(0,0,20,0);             painel.add(tipoPanel,    c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(lblNome,      c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fNome,        c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(lblDoc,       c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fDoc,         c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(lblIe,        c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fIe,          c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(lblMatricula, c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fMatricula,   c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(lblEmail,     c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fEmail,       c);
        c.gridy = row++; c.insets = ins(4,0,10,0); c.ipady=0;  painel.add(sep("Contato"), c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(lblCelular,   c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(painelCelular,c);
        c.gridy = row++; c.insets = ins(4,0,10,0); c.ipady=0;  painel.add(sep("Acesso ao Sistema"), c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(lblUsuario,   c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fUsuario,     c);
        c.gridy = row++; c.insets = ins(0,0, 4,0); c.ipady=0;  painel.add(lblSenha,     c);
        c.gridy = row++; c.insets = ins(0,0,14,0); c.ipady=6;  painel.add(fSenha,       c);
        c.gridy = row++; c.insets = ins(4,0,10,0); c.ipady=0;  painel.add(sep("Informações"), c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(lblCategoria, c);
        c.gridy = row++; c.insets = ins(0,0,14,0);             painel.add(catPanel,     c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(lblSexo,      c);
        c.gridy = row++; c.insets = ins(0,0,14,0);             painel.add(sexoPanel,    c);
        c.gridy = row++; c.insets = ins(0,0, 4,0);             painel.add(lblStatus,    c);
        c.gridy = row++; c.insets = ins(0,0,24,0);             painel.add(statusPanel,  c);
        c.gridy = row;   c.insets = ins(0,0, 0,0); c.ipady=10; painel.add(btnSalvar,    c);

        JScrollPane scroll = new JScrollPane(painel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        dialog.setContentPane(scroll);
        dialog.setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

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

    private JPanel radioPanel(JRadioButton a, JRadioButton b) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(Box.createHorizontalStrut(20));
        p.add(b);
        return p;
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

    private JLabel sep(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(Tema.PRIMARIA);
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                new EmptyBorder(0, 0, 6, 0)));
        return l;
    }

    private Insets ins(int t, int l, int b, int r) { return new Insets(t, l, b, r); }

    // ── Dados ────────────────────────────────────────────────────────────────

    private void filtrar() {
        String termo = campoBusca.getText().trim().toLowerCase();
        List<Funcionario> todos = service.listarTodos();
        if (termo.isEmpty()) { recarregarTabela(todos); return; }
        recarregarTabela(todos.stream()
                .filter(f -> f.getNome().toLowerCase().contains(termo)
                          || f.getMatricula().toLowerCase().contains(termo))
                .toList());
    }

    private void recarregarTabela(List<Funcionario> lista) {
        modelo.setRowCount(0);
        for (Funcionario f : lista)
            modelo.addRow(new Object[]{
                    f.getId(), f.getNome(), f.getMatricula(), f.getEmail(),
                    f.getCategoria(), f.getSexo(), f.getStatus(), ""});
    }

    // ── Renderer ─────────────────────────────────────────────────────────────

    private static class RenderBotoes extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 10));
            p.setBackground(sel ? Tema.SELECAO : Color.WHITE);
            JButton b = new JButton("Editar");
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setForeground(Color.WHITE);
            b.setBackground(Tema.ATUALIZAR);
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(72, 32));
            p.add(b);
            return p;
        }
    }
}
