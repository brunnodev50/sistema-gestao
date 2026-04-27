package com.sistema.ui;

import com.sistema.service.EmailService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Properties;

public class ConfigEmailDialog extends JDialog {

    private final JTextField     tfHost    = new JTextField(24);
    private final JTextField     tfPorta   = new JTextField(8);
    private final JCheckBox      chkSSL    = new JCheckBox("SSL/TLS (porta 465)");
    private final JTextField     tfUsuario = new JTextField(24);
    private final JPasswordField tfSenha   = new JPasswordField(24);

    public ConfigEmailDialog(Frame owner) {
        super(owner, "Configurações de E-mail SMTP", true);
        setResizable(false);
        construirUI();
        carregarConfig();
        pack();
        setMinimumSize(new Dimension(520, 0));
        setLocationRelativeTo(owner);
    }

    private void construirUI() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBorder(new EmptyBorder(24, 28, 20, 28));
        content.setBackground(Color.WHITE);

        // Atalhos de provedor
        JPanel provs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        provs.setOpaque(false);
        JLabel lblProv = new JLabel("Atalhos: ");
        lblProv.setFont(Tema.FONTE_NORMAL);
        lblProv.setForeground(Tema.TEXTO_MUTED);
        provs.add(lblProv);
        provs.add(btnProvider("Gmail",     "smtp.gmail.com",        587, false));
        provs.add(btnProvider("Gmail SSL", "smtp.gmail.com",        465, true));
        provs.add(btnProvider("Outlook",   "smtp-mail.outlook.com", 587, false));
        provs.add(btnProvider("Yahoo",     "smtp.mail.yahoo.com",   587, false));
        provs.add(btnProvider("Brevo",     "smtp-relay.brevo.com",  587, false));

        // Formulário
        estilizarCampo(tfHost);
        estilizarCampo(tfPorta);
        estilizarCampo(tfUsuario);
        tfSenha.setFont(Tema.FONTE_CAMPO);
        tfSenha.setBackground(Color.WHITE);
        tfSenha.setBorder(tfHost.getBorder());
        chkSSL.setFont(Tema.FONTE_NORMAL);
        chkSSL.setForeground(Tema.TEXTO_ESCURO);
        chkSSL.setOpaque(false);
        chkSSL.addActionListener(e -> tfPorta.setText(chkSSL.isSelected() ? "465" : "587"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 10);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; c.fill = GridBagConstraints.NONE;   c.weightx = 0;
        form.add(rotulo("Servidor SMTP:"), c);
        c.gridx = 1; c.gridwidth = 3; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        form.add(tfHost, c);
        c.gridwidth = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0;

        c.gridx = 0; c.gridy = 1;
        form.add(rotulo("Porta:"), c);
        c.gridx = 1;
        tfPorta.setPreferredSize(new Dimension(70, tfPorta.getPreferredSize().height));
        form.add(tfPorta, c);
        c.gridx = 2; c.gridwidth = 2;
        form.add(chkSSL, c);
        c.gridwidth = 1;

        c.gridx = 0; c.gridy = 2;
        form.add(rotulo("E-mail / Usuário:"), c);
        c.gridx = 1; c.gridwidth = 3; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        form.add(tfUsuario, c);
        c.gridwidth = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0;

        c.gridx = 0; c.gridy = 3;
        form.add(rotulo("Senha / App Password:"), c);
        c.gridx = 1; c.gridwidth = 3; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        form.add(tfSenha, c);
        c.gridwidth = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0;

        JLabel nota = new JLabel(
            "<html><font color='#9ca3af'>Para Gmail, crie uma <b>Senha de App</b>: " +
            "Conta Google → Segurança → Senhas de app.</font></html>");
        nota.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Botões
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        BotaoArredondado btnTestar = new BotaoArredondado("Testar Conexão",
                new Color(37, 99, 235), new Color(29, 78, 216), 8);
        btnTestar.setPreferredSize(new Dimension(160, 36));
        btnTestar.addActionListener(e -> testarConexao());

        BotaoArredondado btnSalvar = new BotaoArredondado("Salvar",
                Tema.PRIMARIA, Tema.PRIMARIA_HOV, 8);
        btnSalvar.setPreferredSize(new Dimension(100, 36));
        btnSalvar.addActionListener(e -> salvar());

        BotaoArredondado btnCancelar = new BotaoArredondado("Cancelar",
                new Color(107, 114, 128), new Color(75, 85, 99), 8);
        btnCancelar.setPreferredSize(new Dimension(100, 36));
        btnCancelar.addActionListener(e -> dispose());

        btns.add(btnTestar);
        btns.add(btnCancelar);
        btns.add(btnSalvar);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(form, BorderLayout.CENTER);
        center.add(nota, BorderLayout.SOUTH);

        content.add(provs,  BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(btns,   BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void carregarConfig() {
        Properties p = EmailService.carregarConfig();
        tfHost.setText(p.getProperty("host",    ""));
        tfPorta.setText(p.getProperty("porta",  "587"));
        tfUsuario.setText(p.getProperty("usuario", ""));
        tfSenha.setText(p.getProperty("senha",  ""));
        chkSSL.setSelected(Boolean.parseBoolean(p.getProperty("ssl", "false")));
    }

    private void salvar() {
        String host     = tfHost.getText().trim();
        String portaStr = tfPorta.getText().trim();
        String usuario  = tfUsuario.getText().trim();
        String senha    = new String(tfSenha.getPassword()).trim();

        if (host.isEmpty() || usuario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Servidor e e-mail são obrigatórios.",
                "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int porta;
        try { porta = Integer.parseInt(portaStr); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Porta inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            EmailService.salvarConfig(host, porta, chkSSL.isSelected(), usuario, senha);
            JOptionPane.showMessageDialog(this, "Configurações salvas com sucesso!",
                "Salvo", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void testarConexao() {
        String host     = tfHost.getText().trim();
        String portaStr = tfPorta.getText().trim();
        String usuario  = tfUsuario.getText().trim();
        String senha    = new String(tfSenha.getPassword()).trim();
        boolean ssl     = chkSSL.isSelected();

        if (host.isEmpty() || usuario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha servidor e e-mail.",
                "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int porta;
        try { porta = Integer.parseInt(portaStr); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Porta inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        final int portaFinal = porta;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            try {
                EmailService.salvarConfig(host, portaFinal, ssl, usuario, senha);
                EmailService.enviar(usuario, "Teste GestãoPro",
                    "Configuração de e-mail funcionando corretamente.");
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    JOptionPane.showMessageDialog(ConfigEmailDialog.this,
                        "E-mail de teste enviado para " + usuario + " com sucesso!",
                        "Conexão OK", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    JOptionPane.showMessageDialog(ConfigEmailDialog.this,
                        "Falha na conexão:\n" + ex.getMessage(),
                        "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private JButton btnProvider(String label, String host, int porta, boolean ssl) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setForeground(new Color(67, 56, 202));
        btn.setBackground(new Color(237, 233, 254));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(196, 181, 253), 1, true),
            new EmptyBorder(3, 10, 3, 10)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> {
            tfHost.setText(host);
            tfPorta.setText(String.valueOf(porta));
            chkSSL.setSelected(ssl);
        });
        return btn;
    }

    private JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.FONTE_SUBTIT);
        l.setForeground(Tema.TEXTO_ESCURO);
        return l;
    }

    private void estilizarCampo(JTextField tf) {
        tf.setFont(Tema.FONTE_CAMPO);
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }
}
