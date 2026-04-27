package com.sistema.ui;

import com.sistema.SessaoAtual;
import com.sistema.model.Funcionario;
import com.sistema.service.FuncionarioService;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Optional;

public class MeuPerfilDialog extends JDialog {

    private final FuncionarioService svc = new FuncionarioService();
    private Funcionario funcionario;
    private byte[] fotoHolder;

    private JLabel         lblFoto;
    private JTextField     tfNome, tfDocumento, tfIe, tfEmail, tfCelular;
    private JComboBox<String> cbTipo, cbSexo;
    private JCheckBox      chkWpp;
    private JPasswordField tfSenhaAtual, tfNovaSenha, tfConfirmar;

    public MeuPerfilDialog(Frame owner) {
        super(owner, "Meu Perfil", true);
        setResizable(false);

        Optional<Funcionario> opt = svc.buscarPorLoginUsuario(SessaoAtual.login);
        if (opt.isEmpty()) { dispose(); return; }
        funcionario = opt.get();
        fotoHolder  = funcionario.getFoto();

        construirUI();
        preencherCampos();
        pack();
        setMinimumSize(new Dimension(560, 0));
        setLocationRelativeTo(owner);
    }

    private void construirUI() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.add(criarPainelFoto(), BorderLayout.NORTH);
        content.add(criarFormulario(), BorderLayout.CENTER);
        content.add(criarBotoes(),     BorderLayout.SOUTH);
        setContentPane(content);
    }

    // ── Foto ─────────────────────────────────────────────────────────────────

    private JPanel criarPainelFoto() {
        lblFoto = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getIcon() != null) {
                    g2.setClip(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                    super.paintComponent(g2);
                } else {
                    g2.setColor(new Color(237, 233, 254));
                    g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                    g2.setColor(new Color(167, 139, 250));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 38));
                    g2.setColor(new Color(109, 40, 217));
                    FontMetrics fm = g2.getFontMetrics();
                    String ini = iniciais(funcionario.getNome());
                    g2.drawString(ini,
                        (getWidth()  - fm.stringWidth(ini)) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                }
                g2.dispose();
            }
        };
        lblFoto.setPreferredSize(new Dimension(120, 120));
        lblFoto.setOpaque(false);
        mostrarFoto(fotoHolder);

        JButton btnEscolher = botaoFoto("Escolher Foto");
        btnEscolher.addActionListener(e -> escolherFoto());

        JButton btnRemover = botaoFoto("Remover");
        btnRemover.addActionListener(e -> { fotoHolder = null; mostrarFoto(null); });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btns.setOpaque(false);
        btns.add(btnEscolher);
        btns.add(btnRemover);

        JLabel lblNome = new JLabel(funcionario.getNome(), SwingConstants.CENTER);
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblNome.setForeground(Tema.TEXTO_ESCURO);
        lblNome.setAlignmentX(CENTER_ALIGNMENT);
        lblNome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JLabel lblInfo = new JLabel(
            funcionario.getCategoria() + "  ·  @" + funcionario.getLoginUsuario(),
            SwingConstants.CENTER);
        lblInfo.setFont(Tema.FONTE_NORMAL);
        lblInfo.setForeground(Tema.TEXTO_MUTED);
        lblInfo.setAlignmentX(CENTER_ALIGNMENT);
        lblInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setBorder(new EmptyBorder(22, 24, 16, 24));

        lblFoto.setAlignmentX(CENTER_ALIGNMENT);
        btns.setAlignmentX(CENTER_ALIGNMENT);

        box.add(lblFoto);
        box.add(Box.createVerticalStrut(10));
        box.add(btns);
        box.add(Box.createVerticalStrut(8));
        box.add(lblNome);
        box.add(Box.createVerticalStrut(2));
        box.add(lblInfo);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(250, 249, 255));
        wrapper.add(box, BorderLayout.CENTER);
        wrapper.add(new JSeparator(), BorderLayout.SOUTH);
        return wrapper;
    }

    // ── Formulário ────────────────────────────────────────────────────────────

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 28, 4, 28));

        cbTipo  = new JComboBox<>(new String[]{"CPF", "CNPJ"});
        cbSexo  = new JComboBox<>(new String[]{"Masculino", "Feminino", "Outro"});
        estilizarCombo(cbTipo); estilizarCombo(cbSexo);

        tfNome      = campo(); tfDocumento = campo();
        tfIe        = campo(); tfEmail     = campo();
        tfCelular   = campo();
        chkWpp      = new JCheckBox("WhatsApp");
        chkWpp.setFont(Tema.FONTE_NORMAL);
        chkWpp.setOpaque(false);

        tfSenhaAtual = senhaField(); tfNovaSenha = senhaField(); tfConfirmar = senhaField();

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 0, 4, 8);
        c.anchor = GridBagConstraints.WEST;

        // Nome (span 4)
        lin(p, c, 0, "Nome Completo", tfNome, 3);

        // Tipo + Documento
        c.gridx = 0; c.gridy = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        p.add(rot("Tipo"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 0.25;
        p.add(cbTipo, c);
        c.gridx = 2; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        p.add(rot("Documento"), c);
        c.gridx = 3; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 0.75;
        p.add(tfDocumento, c); c.weightx = 0;

        // IE + Sexo
        c.gridx = 0; c.gridy = 2; c.fill = GridBagConstraints.NONE;
        p.add(rot("IE / RG"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 0.5;
        p.add(tfIe, c);
        c.gridx = 2; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        p.add(rot("Sexo"), c);
        c.gridx = 3; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 0.5;
        p.add(cbSexo, c); c.weightx = 0;

        // E-mail (span 4)
        lin(p, c, 3, "E-mail", tfEmail, 3);

        // Celular + WhatsApp
        c.gridx = 0; c.gridy = 4; c.fill = GridBagConstraints.NONE;
        p.add(rot("Celular"), c);
        c.gridx = 1; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        p.add(tfCelular, c);
        c.gridx = 3; c.gridwidth = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        p.add(chkWpp, c);

        // Separador senha
        c.gridx = 0; c.gridy = 5; c.gridwidth = 4;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(14, 0, 10, 0);
        p.add(separadorSenha(), c);
        c.insets = new Insets(4, 0, 4, 8); c.gridwidth = 1;

        // Senha atual, nova, confirmar
        lin(p, c, 6, "Senha Atual",    tfSenhaAtual, 3);
        lin(p, c, 7, "Nova Senha",     tfNovaSenha,  3);
        lin(p, c, 8, "Confirmar",      tfConfirmar,  3);

        return p;
    }

    private void lin(JPanel p, GridBagConstraints c, int row, String label,
                     JComponent field, int span) {
        c.gridx = 0; c.gridy = row; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.gridwidth = 1;
        p.add(rot(label), c);
        c.gridx = 1; c.gridwidth = span; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        p.add(field, c);
        c.gridwidth = 1; c.weightx = 0;
    }

    private JPanel criarBotoes() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA));

        BotaoArredondado btnCancelar = new BotaoArredondado("Cancelar",
                new Color(107, 114, 128), new Color(75, 85, 99), 8);
        btnCancelar.setPreferredSize(new Dimension(110, 38));
        btnCancelar.addActionListener(e -> dispose());

        BotaoArredondado btnSalvar = new BotaoArredondado("Salvar Perfil",
                Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        btnSalvar.setPreferredSize(new Dimension(130, 38));
        btnSalvar.addActionListener(e -> salvar());

        p.add(btnCancelar);
        p.add(btnSalvar);
        return p;
    }

    // ── Lógica ───────────────────────────────────────────────────────────────

    private void preencherCampos() {
        tfNome.setText(funcionario.getNome());
        cbTipo.setSelectedItem(funcionario.getTipo() != null ? funcionario.getTipo() : "CPF");
        tfDocumento.setText(nvl(funcionario.getDocumento()));
        tfIe.setText(nvl(funcionario.getIe()));
        tfEmail.setText(nvl(funcionario.getEmail()));
        tfCelular.setText(nvl(funcionario.getCelular()));
        chkWpp.setSelected(funcionario.isCelularWhatsapp());
        cbSexo.setSelectedItem(funcionario.getSexo() != null ? funcionario.getSexo() : "Masculino");
    }

    private void salvar() {
        String nome = tfNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome é obrigatório.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String senhaAtualStr = new String(tfSenhaAtual.getPassword()).trim();
        String novaSenhaStr  = new String(tfNovaSenha.getPassword()).trim();
        String confirmarStr  = new String(tfConfirmar.getPassword()).trim();

        if (!senhaAtualStr.isEmpty() || !novaSenhaStr.isEmpty()) {
            if (senhaAtualStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe a senha atual para alterá-la.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (novaSenhaStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe a nova senha.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!novaSenhaStr.equals(confirmarStr)) {
                JOptionPane.showMessageDialog(this, "As senhas não coincidem.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!svc.trocarSenha(funcionario.getId(), senhaAtualStr, novaSenhaStr)) {
                JOptionPane.showMessageDialog(this, "Senha atual incorreta.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
                tfSenhaAtual.setText("");
                tfSenhaAtual.requestFocus();
                return;
            }
        }

        svc.atualizarPerfil(
            funcionario.getId(), nome,
            tfEmail.getText().trim(), tfCelular.getText().trim(),
            chkWpp.isSelected(),
            (String) cbTipo.getSelectedItem(),
            tfDocumento.getText().trim(), tfIe.getText().trim(),
            (String) cbSexo.getSelectedItem(),
            prepararImagem(fotoHolder)
        );

        SessaoAtual.nome = nome;
        JOptionPane.showMessageDialog(this, "Perfil atualizado com sucesso!", "Salvo",
            JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private void escolherFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Imagens (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(fc.getSelectedFile().toPath());
            fotoHolder = bytes;
            mostrarFoto(bytes);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar imagem: " + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Imagem ────────────────────────────────────────────────────────────────

    private void mostrarFoto(byte[] bytes) {
        if (bytes == null || bytes.length == 0) { lblFoto.setIcon(null); return; }
        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(bytes));
            if (src == null) { lblFoto.setIcon(null); return; }
            int sz = 120;
            double scale = Math.max((double) sz / src.getWidth(), (double) sz / src.getHeight());
            int sw = (int)(src.getWidth() * scale), sh = (int)(src.getHeight() * scale);
            BufferedImage canvas = new BufferedImage(sz, sz, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = canvas.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(src, (sz - sw) / 2, (sz - sh) / 2, sw, sh, null);
            g2.dispose();
            lblFoto.setIcon(new ImageIcon(canvas));
        } catch (IOException ex) { lblFoto.setIcon(null); }
        lblFoto.repaint();
    }

    private static byte[] prepararImagem(byte[] original) {
        if (original == null || original.length == 0) return null;
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(original));
            if (img == null) return original;
            int max = 300, w = img.getWidth(), h = img.getHeight();
            if (w <= max && h <= max) return original;
            double scale = Math.min((double) max / w, (double) max / h);
            int nw = (int)(w * scale), nh = (int)(h * scale);
            BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, 0, 0, nw, nh, null);
            g2.dispose();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(out, "jpg", baos);
            return baos.toByteArray();
        } catch (IOException e) { return original; }
    }

    private static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "?";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase();
        return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase();
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    private JTextField campo() {
        JTextField tf = new JTextField();
        tf.setFont(Tema.FONTE_CAMPO);
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            new EmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    private JPasswordField senhaField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(Tema.FONTE_CAMPO);
        pf.setBackground(Color.WHITE);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            new EmptyBorder(5, 8, 5, 8)));
        return pf;
    }

    private JLabel rot(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_SUBTIT);
        l.setForeground(Tema.TEXTO_ESCURO);
        return l;
    }

    private JButton botaoFoto(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setForeground(new Color(67, 56, 202));
        btn.setBackground(new Color(237, 233, 254));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(196, 181, 253), 1, true),
            new EmptyBorder(4, 12, 4, 12)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void estilizarCombo(JComboBox<String> cb) {
        cb.setFont(Tema.FONTE_CAMPO);
        cb.setBackground(Color.WHITE);
    }

    private JPanel separadorSenha() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        JLabel lbl = new JLabel("Alterar Senha  (deixe em branco para não alterar)");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(Tema.TEXTO_MUTED);
        JSeparator sep = new JSeparator();
        sep.setForeground(Tema.BORDA);
        p.add(lbl, BorderLayout.WEST);
        p.add(sep, BorderLayout.CENTER);
        return p;
    }

    private static String nvl(String s) { return s != null ? s : ""; }
}
