package com.sistema.service;

import javax.net.ssl.*;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Properties;

public class EmailService {

    private static final String CONFIG_FILE = "email.properties";

    public static boolean estaConfigurado() {
        Properties p = carregarConfig();
        return !p.getProperty("host",    "").trim().isEmpty()
            && !p.getProperty("usuario", "").trim().isEmpty()
            && !p.getProperty("senha",   "").trim().isEmpty();
    }

    public static Properties carregarConfig() {
        Properties p = new Properties();
        File f = new File(CONFIG_FILE);
        if (f.exists()) {
            try (FileInputStream fis = new FileInputStream(f)) {
                p.load(fis);
            } catch (IOException ignored) {}
        }
        return p;
    }

    public static void salvarConfig(String host, int porta, boolean ssl,
                                     String usuario, String senha) throws IOException {
        Properties p = new Properties();
        p.setProperty("host",    host);
        p.setProperty("porta",   String.valueOf(porta));
        p.setProperty("ssl",     String.valueOf(ssl));
        p.setProperty("usuario", usuario);
        p.setProperty("senha",   senha);
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            p.store(fos, null);
        }
    }

    public static void enviar(String destinatario, String assunto, String corpo) throws Exception {
        Properties cfg = carregarConfig();
        String  host    = cfg.getProperty("host",    "").trim();
        int     porta   = Integer.parseInt(cfg.getProperty("porta",   "587").trim());
        boolean ssl     = Boolean.parseBoolean(cfg.getProperty("ssl", "false").trim());
        String  usuario = cfg.getProperty("usuario", "").trim();
        String  senha   = cfg.getProperty("senha",   "").trim();

        if (ssl) {
            enviarSSL(host, porta, usuario, senha, destinatario, assunto, corpo);
        } else {
            enviarSTARTTLS(host, porta, usuario, senha, destinatario, assunto, corpo);
        }
    }

    // ── SSL direto (porta 465) ─────────────────────────────────────────────────

    private static void enviarSSL(String host, int porta, String usuario, String senha,
                                   String dest, String assunto, String corpo) throws Exception {
        SSLSocketFactory sf = (SSLSocketFactory) SSLSocketFactory.getDefault();
        try (SSLSocket socket = (SSLSocket) sf.createSocket(host, porta)) {
            socket.startHandshake();
            lerResposta(socket.getInputStream());
            sessao(socket.getInputStream(), socket.getOutputStream(),
                   usuario, senha, dest, assunto, corpo);
        }
    }

    // ── STARTTLS (porta 587) ───────────────────────────────────────────────────

    private static void enviarSTARTTLS(String host, int porta, String usuario, String senha,
                                        String dest, String assunto, String corpo) throws Exception {
        try (Socket plain = new Socket(host, porta)) {
            InputStream  pIn  = plain.getInputStream();
            OutputStream pOut = plain.getOutputStream();
            lerResposta(pIn);
            cmd(pOut, pIn, "EHLO localhost");
            cmd(pOut, pIn, "STARTTLS");

            SSLSocketFactory sf = (SSLSocketFactory) SSLSocketFactory.getDefault();
            SSLSocket ssl = (SSLSocket) sf.createSocket(plain, host, porta, true);
            ssl.startHandshake();
            sessao(ssl.getInputStream(), ssl.getOutputStream(),
                   usuario, senha, dest, assunto, corpo);
        }
    }

    // ── Sessão SMTP autenticada ────────────────────────────────────────────────

    private static void sessao(InputStream in, OutputStream out,
                                String usuario, String senha,
                                String dest, String assunto, String corpo) throws Exception {
        cmd(out, in, "EHLO localhost");
        cmd(out, in, "AUTH LOGIN");
        cmd(out, in, b64(usuario));
        cmd(out, in, b64(senha));
        cmd(out, in, "MAIL FROM:<" + usuario + ">");
        cmd(out, in, "RCPT TO:<" + dest + ">");
        cmd(out, in, "DATA");

        byte[] bodyBytes = corpo.getBytes(StandardCharsets.UTF_8);
        String bodyB64   = Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                                  .encodeToString(bodyBytes);
        String msg = "From: " + usuario + "\r\n"
                   + "To: " + dest + "\r\n"
                   + "Subject: =?UTF-8?B?" + b64(assunto) + "?=\r\n"
                   + "MIME-Version: 1.0\r\n"
                   + "Content-Type: text/plain; charset=UTF-8\r\n"
                   + "Content-Transfer-Encoding: base64\r\n"
                   + "\r\n"
                   + bodyB64 + "\r\n"
                   + ".\r\n";
        out.write(msg.getBytes(StandardCharsets.US_ASCII));
        out.flush();

        String resp = lerResposta(in);
        if (!resp.isEmpty() && resp.charAt(0) != '2')
            throw new IOException("Erro ao enviar mensagem: " + resp);

        out.write("QUIT\r\n".getBytes(StandardCharsets.US_ASCII));
        out.flush();
    }

    // ── Helpers SMTP ──────────────────────────────────────────────────────────

    private static void cmd(OutputStream out, InputStream in, String command) throws IOException {
        out.write((command + "\r\n").getBytes(StandardCharsets.US_ASCII));
        out.flush();
        String resp = lerResposta(in);
        if (!resp.isEmpty() && resp.charAt(0) != '2' && resp.charAt(0) != '3')
            throw new IOException("SMTP " + command.split(" ")[0] + ": " + resp);
    }

    private static String lerResposta(InputStream in) throws IOException {
        StringBuilder line = new StringBuilder();
        String last = "";
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\r') continue;
            if (b == '\n') {
                last = line.toString();
                line = new StringBuilder();
                if (last.length() < 4 || last.charAt(3) != '-') break;
            } else {
                line.append((char) b);
            }
        }
        return last;
    }

    private static String b64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
}
