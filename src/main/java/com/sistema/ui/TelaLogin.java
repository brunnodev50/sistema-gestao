package com.sistema.ui;

import com.sistema.model.Funcionario;
import com.sistema.service.FuncionarioService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.Insets;
import java.util.Optional;

public class TelaLogin extends JFrame {
    private final FuncionarioService funcionarioService = new FuncionarioService();

    private CampoTexto campoUsuario;
    private JPasswordField campoSenha;
    private JLabel lblErro;

    public TelaLogin() {
        setTitle("Sistema de Clientes — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(false);
        setResizable(false);
        construirUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void construirUI() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 230));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(44, 48, 44, 48));
        card.setPreferredSize(new Dimension(420, 510));

        campoUsuario = new CampoTexto("Digite seu usuário", 20);
        campoUsuario.setHorizontalAlignment(JTextField.CENTER);
        campoSenha   = new JPasswordField(20);
        campoSenha.setHorizontalAlignment(JTextField.CENTER);
        campoSenha.setFont(Tema.FONTE_CAMPO);
        campoSenha.setOpaque(true);
        campoSenha.setBackground(Color.WHITE);
        campoSenha.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));

        lblErro = new JLabel(" ");
        lblErro.setFont(Tema.FONTE_NORMAL);
        lblErro.setForeground(Tema.PERIGO);

        BotaoArredondado btnLogin = new BotaoArredondado(
            "Entrar", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 12);
        btnLogin.addActionListener(e -> tentarLogin());

        campoSenha.addActionListener(e -> tentarLogin());
        campoUsuario.addActionListener(e -> campoSenha.requestFocus());

        JLabel titulo = new JLabel("Bem-vindo de volta", SwingConstants.CENTER);
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO_ESCURO);

        JLabel subtitulo = new JLabel("Faça login para continuar", SwingConstants.CENTER);
        subtitulo.setFont(Tema.FONTE_NORMAL);
        subtitulo.setForeground(Tema.TEXTO_MUTED);

        JLabel lblUsuario = new JLabel("Usuário");
        lblUsuario.setFont(Tema.FONTE_SUBTIT);
        lblUsuario.setForeground(Tema.TEXTO_ESCURO);

        JLabel lblSenha = new JLabel("Senha");
        lblSenha.setFont(Tema.FONTE_SUBTIT);
        lblSenha.setForeground(Tema.TEXTO_ESCURO);

        // Todos os itens usam fill=HORIZONTAL + weightx=1 → mesma largura
        GridBagConstraints c = new GridBagConstraints();
        c.gridx   = 0;
        c.fill    = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.anchor  = GridBagConstraints.CENTER;

        c.gridy = 0; c.insets = new Insets(0,  0, 6,  0); card.add(titulo,       c);
        c.gridy = 1; c.insets = new Insets(0,  0, 32, 0); card.add(subtitulo,    c);
        c.gridy = 2; c.insets = new Insets(0,  0, 6,  0); card.add(lblUsuario,   c);
        c.gridy = 3; c.insets = new Insets(0,  0, 16, 0); card.add(campoUsuario, c);
        c.gridy = 4; c.insets = new Insets(0,  0, 6,  0); card.add(lblSenha,     c);
        c.gridy = 5; c.insets = new Insets(0,  0, 10, 0); card.add(campoSenha,   c);
        c.gridy = 6; c.insets = new Insets(0,  0, 16, 0); card.add(lblErro,      c);
        c.gridy = 7; c.insets = new Insets(0,  0, 0,  0);
        c.ipady = 14;                                       card.add(btnLogin,     c);

        c.ipady = 0;
        JButton btnEsqueceu = new JButton("<html><u>Esqueceu a senha?</u></html>");
        btnEsqueceu.setFont(Tema.FONTE_NORMAL);
        btnEsqueceu.setForeground(Tema.PRIMARIA);
        btnEsqueceu.setBackground(new Color(255, 255, 255, 0));
        btnEsqueceu.setBorderPainted(false);
        btnEsqueceu.setContentAreaFilled(false);
        btnEsqueceu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEsqueceu.setHorizontalAlignment(SwingConstants.CENTER);
        btnEsqueceu.addActionListener(e -> new RedefinirSenhaDialog(TelaLogin.this).setVisible(true));
        c.gridy = 8; c.insets = new Insets(12, 0, 0, 0);   card.add(btnEsqueceu,  c);

        PainelFundo fundo = new PainelFundo();
        fundo.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(50, 60, 50, 60);
        fundo.add(card, gbc);
        setContentPane(fundo);
    }

    private void tentarLogin() {
        String u = campoUsuario.getText().trim();
        String s = new String(campoSenha.getPassword()).trim();

        Optional<Funcionario> func = funcionarioService.buscarPorLogin(u, s);
        if (func.isPresent()) {
            com.sistema.SessaoAtual.iniciar(
                func.get().getLoginUsuario(), func.get().getNome(), func.get().getCategoria());
            abrirSistema(func.get().getNome(), func.get().getCategoria());
        } else {
            lblErro.setText("Usuário ou senha incorretos.");
            campoSenha.setText("");
            shake();
        }
    }

    private void abrirSistema(String nome, String categoria) {
        dispose();
        SwingUtilities.invokeLater(() -> new TelaPrincipal(nome, categoria).setVisible(true));
    }

    private void shake() {
        Point p = getLocation();
        Timer t = new Timer(30, null);
        int[] seq = {-8, 8, -6, 6, -4, 4, 0};
        int[] idx = {0};
        t.addActionListener(e -> {
            setLocation(p.x + seq[idx[0]], p.y);
            idx[0]++;
            if (idx[0] >= seq.length) { t.stop(); setLocation(p); }
        });
        t.start();
    }

    private static class PainelFundo extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, new Color(67, 56, 202),
                getWidth(), getHeight(), new Color(139, 92, 246));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
