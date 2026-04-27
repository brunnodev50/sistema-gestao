package com.sistema.ui;

import com.sistema.model.Funcionario;
import com.sistema.service.EmailService;
import com.sistema.service.FuncionarioService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Optional;
import java.util.Random;

public class RedefinirSenhaDialog extends JDialog {

    private final FuncionarioService svc = new FuncionarioService();

    private CardLayout cards;
    private JPanel     cardPanel;

    // Estado da sessão
    private int    funcionarioId;
    private String emailFuncionario;

    // Passo 1
    private JTextField tfLogin;

    // Passo 2
    private JTextField[]      camposOTP;
    private JLabel            lblEmailEnviado;
    private JLabel            lblTimer;
    private JButton           btnVerificar;
    private javax.swing.Timer countdown;
    private int               segundosRestantes;

    // Passo 3
    private JPasswordField tfNovaSenha;
    private JPasswordField tfConfirmar;

    public RedefinirSenhaDialog(Frame owner) {
        super(owner, "Redefinir Senha", true);
        setResizable(false);
        construirUI();
        pack();
        setMinimumSize(new Dimension(420, 380));
        setLocationRelativeTo(owner);
    }

    private void construirUI() {
        cards     = new CardLayout();
        cardPanel = new JPanel(cards);
        cardPanel.setBackground(Color.WHITE);
        cardPanel.add(criarPasso1(), "passo1");
        cardPanel.add(criarPasso2(), "passo2");
        cardPanel.add(criarPasso3(), "passo3");
        setContentPane(cardPanel);
    }

    // ── Passo 1: informar login ────────────────────────────────────────────────

    private JPanel criarPasso1() {
        JPanel p = painelBase();

        JLabel titulo = titulo("Redefinir Senha");
        JLabel sub    = subtitulo("Informe seu login ou e-mail");

        tfLogin = new JTextField(20);
        tfLogin.setHorizontalAlignment(JTextField.CENTER);
        estilizarCampo(tfLogin);
        tfLogin.addActionListener(e -> enviarCodigo());

        JButton btnEnviar = new BotaoArredondado("Enviar Código",
                Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);
        ((JButton) btnEnviar).setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        ((JButton) btnEnviar).setAlignmentX(LEFT_ALIGNMENT);
        btnEnviar.addActionListener(e -> enviarCodigo());

        JLabel nota = new JLabel(
            "<html><center><font color='#9ca3af'>O código será enviado para o e-mail<br>" +
            "cadastrado no seu perfil do sistema.</font></center></html>");
        nota.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        nota.setHorizontalAlignment(SwingConstants.CENTER);
        nota.setAlignmentX(LEFT_ALIGNMENT);
        nota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        p.add(titulo);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(28));
        p.add(rotulo("Login ou E-mail"));
        p.add(Box.createVerticalStrut(6));
        p.add(tfLogin);
        p.add(Box.createVerticalStrut(20));
        p.add(btnEnviar);
        p.add(Box.createVerticalStrut(18));
        p.add(nota);
        return p;
    }

    // ── Passo 2: digitar código OTP ───────────────────────────────────────────

    private JPanel criarPasso2() {
        JPanel p = painelBase();

        JLabel titulo = titulo("Verificar Código");
        JLabel sub    = subtitulo("Digite o código de 6 dígitos recebido");

        lblEmailEnviado = new JLabel("", SwingConstants.CENTER);
        lblEmailEnviado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEmailEnviado.setForeground(new Color(16, 185, 129));
        lblEmailEnviado.setAlignmentX(LEFT_ALIGNMENT);
        lblEmailEnviado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        camposOTP = criarCamposOTP();
        JPanel otpPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        otpPanel.setOpaque(false);
        otpPanel.setAlignmentX(LEFT_ALIGNMENT);
        otpPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        for (JTextField tf : camposOTP) otpPanel.add(tf);

        lblTimer = new JLabel("", SwingConstants.CENTER);
        lblTimer.setFont(Tema.FONTE_NORMAL);
        lblTimer.setForeground(Tema.TEXTO_MUTED);
        lblTimer.setAlignmentX(LEFT_ALIGNMENT);
        lblTimer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        btnVerificar = new BotaoArredondado("Verificar", Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);
        btnVerificar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnVerificar.setAlignmentX(LEFT_ALIGNMENT);
        btnVerificar.addActionListener(e -> verificarCodigo());

        JButton btnVoltar = new JButton("← Voltar / Reenviar código");
        btnVoltar.setFont(Tema.FONTE_NORMAL);
        btnVoltar.setForeground(Tema.PRIMARIA);
        btnVoltar.setBackground(Color.WHITE);
        btnVoltar.setBorderPainted(false);
        btnVoltar.setContentAreaFilled(false);
        btnVoltar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnVoltar.setAlignmentX(LEFT_ALIGNMENT);
        btnVoltar.addActionListener(e -> {
            if (countdown != null) countdown.stop();
            cards.show(cardPanel, "passo1");
        });

        p.add(titulo);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(10));
        p.add(lblEmailEnviado);
        p.add(Box.createVerticalStrut(24));
        p.add(otpPanel);
        p.add(Box.createVerticalStrut(12));
        p.add(lblTimer);
        p.add(Box.createVerticalStrut(20));
        p.add(btnVerificar);
        p.add(Box.createVerticalStrut(10));
        p.add(btnVoltar);
        return p;
    }

    // ── Passo 3: nova senha ────────────────────────────────────────────────────

    private JPanel criarPasso3() {
        JPanel p = painelBase();

        JLabel titulo = titulo("Nova Senha");
        JLabel sub    = subtitulo("Crie uma nova senha para sua conta");

        tfNovaSenha = new JPasswordField(20);
        estilizarCampoSenha(tfNovaSenha);
        tfNovaSenha.addActionListener(e -> tfConfirmar.requestFocus());

        tfConfirmar = new JPasswordField(20);
        estilizarCampoSenha(tfConfirmar);
        tfConfirmar.addActionListener(e -> redefinirSenha());

        JButton btnRedefinir = new BotaoArredondado("Redefinir Senha",
                Tema.PRIMARIA, Tema.PRIMARIA_HOV, 10);
        ((JButton) btnRedefinir).setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        ((JButton) btnRedefinir).setAlignmentX(LEFT_ALIGNMENT);
        btnRedefinir.addActionListener(e -> redefinirSenha());

        p.add(titulo);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(28));
        p.add(rotulo("Nova Senha"));
        p.add(Box.createVerticalStrut(6));
        p.add(tfNovaSenha);
        p.add(Box.createVerticalStrut(14));
        p.add(rotulo("Confirmar Nova Senha"));
        p.add(Box.createVerticalStrut(6));
        p.add(tfConfirmar);
        p.add(Box.createVerticalStrut(20));
        p.add(btnRedefinir);
        return p;
    }

    // ── Lógica ─────────────────────────────────────────────────────────────────

    private void enviarCodigo() {
        String login = tfLogin.getText().trim();
        if (login.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o login de usuário.",
                "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Optional<Funcionario> opt = svc.buscarPorLoginOuEmail(login);
        if (opt.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Login não encontrado ou usuário inativo.",
                "Não encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Funcionario f = opt.get();
        if (f.getEmail() == null || f.getEmail().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Este usuário não possui e-mail cadastrado.\nContate o administrador.",
                "Sem e-mail", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!EmailService.estaConfigurado()) {
            JOptionPane.showMessageDialog(this,
                "Serviço de e-mail não configurado.\nContate o administrador do sistema.",
                "E-mail não configurado", JOptionPane.ERROR_MESSAGE);
            return;
        }

        funcionarioId    = f.getId();
        emailFuncionario = f.getEmail().trim();
        String codigo    = String.format("%06d", new Random().nextInt(1_000_000));
        long   expMs     = System.currentTimeMillis() + 10L * 60 * 1000;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            try {
                svc.salvarCodigoReset(funcionarioId, codigo, expMs);
                EmailService.enviar(emailFuncionario,
                    "Código de verificação — GestãoPro",
                    "Seu código de verificação é: " + codigo + "\n\n"
                    + "Este código é válido por 10 minutos.\n"
                    + "Se você não solicitou a redefinição de senha, ignore este e-mail.");
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    lblEmailEnviado.setText("Código enviado para: " + mascarEmail(emailFuncionario));
                    for (JTextField tf : camposOTP) tf.setText("");
                    iniciarContagem();
                    cards.show(cardPanel, "passo2");
                    camposOTP[0].requestFocusInWindow();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    JOptionPane.showMessageDialog(this,
                        "Erro ao enviar e-mail:\n" + ex.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void verificarCodigo() {
        String codigo = obterCodigoOTP();
        if (codigo.length() < 6) {
            JOptionPane.showMessageDialog(this, "Digite o código completo de 6 dígitos.",
                "Código incompleto", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!svc.validarCodigo(funcionarioId, codigo)) {
            JOptionPane.showMessageDialog(this, "Código inválido ou expirado.",
                "Código incorreto", JOptionPane.ERROR_MESSAGE);
            for (JTextField tf : camposOTP) tf.setText("");
            camposOTP[0].requestFocusInWindow();
            return;
        }
        if (countdown != null) countdown.stop();
        cards.show(cardPanel, "passo3");
        tfNovaSenha.requestFocusInWindow();
    }

    private void redefinirSenha() {
        String nova     = new String(tfNovaSenha.getPassword());
        String confirma = new String(tfConfirmar.getPassword());

        if (nova.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite a nova senha.",
                "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nova.length() < 4) {
            JOptionPane.showMessageDialog(this, "A senha deve ter ao menos 4 caracteres.",
                "Senha fraca", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!nova.equals(confirma)) {
            JOptionPane.showMessageDialog(this, "As senhas não coincidem.",
                "Erro", JOptionPane.ERROR_MESSAGE);
            tfConfirmar.setText("");
            tfConfirmar.requestFocusInWindow();
            return;
        }
        svc.redefinirSenha(funcionarioId, nova);
        JOptionPane.showMessageDialog(this,
            "Senha redefinida com sucesso!\nVocê já pode fazer login com a nova senha.",
            "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    // ── OTP ───────────────────────────────────────────────────────────────────

    private JTextField[] criarCamposOTP() {
        JTextField[] campos = new JTextField[6];
        for (int i = 0; i < 6; i++) {
            JTextField tf = new JTextField();
            tf.setFont(new Font("Segoe UI", Font.BOLD, 22));
            tf.setHorizontalAlignment(JTextField.CENTER);
            tf.setPreferredSize(new Dimension(46, 56));
            tf.setMaximumSize(new Dimension(46, 56));
            tf.setBackground(Color.WHITE);
            tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 2, true),
                new EmptyBorder(4, 2, 4, 2)
            ));
            campos[i] = tf;
        }
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            ((AbstractDocument) campos[i].getDocument()).setDocumentFilter(new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String s, AttributeSet a)
                        throws BadLocationException {
                    processar(fb, s, idx);
                }
                @Override
                public void replace(FilterBypass fb, int offset, int length, String s, AttributeSet a)
                        throws BadLocationException {
                    processar(fb, s, idx);
                }
                private void processar(FilterBypass fb, String s, int pos)
                        throws BadLocationException {
                    if (s == null) return;
                    for (char c : s.toCharArray()) {
                        if (Character.isDigit(c)) {
                            fb.replace(0, fb.getDocument().getLength(), String.valueOf(c), null);
                            if (pos < 5) campos[pos + 1].requestFocus();
                            break;
                        }
                    }
                }
            });
            final JTextField tf = campos[i];
            tf.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && tf.getText().isEmpty() && idx > 0) {
                        campos[idx - 1].requestFocus();
                        campos[idx - 1].setText("");
                    } else if (e.getKeyCode() == KeyEvent.VK_LEFT  && idx > 0) {
                        campos[idx - 1].requestFocus();
                    } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && idx < 5) {
                        campos[idx + 1].requestFocus();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        verificarCodigo();
                    }
                }
            });
        }
        return campos;
    }

    private String obterCodigoOTP() {
        StringBuilder sb = new StringBuilder();
        for (JTextField tf : camposOTP) sb.append(tf.getText());
        return sb.toString();
    }

    // ── Contagem regressiva ────────────────────────────────────────────────────

    private void iniciarContagem() {
        if (countdown != null) countdown.stop();
        segundosRestantes = 600;
        btnVerificar.setEnabled(true);
        lblTimer.setForeground(Tema.TEXTO_MUTED);
        countdown = new javax.swing.Timer(1000, e -> {
            segundosRestantes--;
            int min = segundosRestantes / 60;
            int seg = segundosRestantes % 60;
            lblTimer.setText(String.format("Código válido por: %d:%02d", min, seg));
            if (segundosRestantes <= 0) {
                countdown.stop();
                lblTimer.setText("Código expirado. Clique em Voltar para reenviar.");
                lblTimer.setForeground(Tema.PERIGO);
                btnVerificar.setEnabled(false);
            }
        });
        countdown.start();
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    private JPanel painelBase() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(32, 36, 28, 36));
        return p;
    }

    private JLabel titulo(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l.setForeground(Tema.TEXTO_ESCURO);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return l;
    }

    private JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(Tema.FONTE_NORMAL);
        l.setForeground(Tema.TEXTO_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        return l;
    }

    private JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_SUBTIT);
        l.setForeground(Tema.TEXTO_ESCURO);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void estilizarCampo(JTextField tf) {
        tf.setFont(Tema.FONTE_CAMPO);
        tf.setBackground(Color.WHITE);
        tf.setHorizontalAlignment(JTextField.CENTER);
        tf.setAlignmentX(LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private void estilizarCampoSenha(JPasswordField tf) {
        tf.setFont(Tema.FONTE_CAMPO);
        tf.setBackground(Color.WHITE);
        tf.setHorizontalAlignment(JTextField.CENTER);
        tf.setAlignmentX(LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private static String mascarEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) return "*@" + email.substring(Math.min(at + 1, email.length()));
        return email.charAt(0) + "*****" + email.substring(at);
    }
}
