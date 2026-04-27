package com.sistema.api;

import com.sistema.model.Funcionario;
import com.sistema.service.EmailService;
import com.sistema.service.FuncionarioService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class ResetSenhaHandler implements HttpHandler {

    private final FuncionarioService svc = new FuncionarioService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }
        if (!"POST".equals(method)) {
            ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}"); return;
        }

        String path = ex.getRequestURI().getPath();
        if      (path.endsWith("/solicitar"))  solicitar(ex);
        else if (path.endsWith("/verificar"))  verificar(ex);
        else if (path.endsWith("/confirmar"))  confirmar(ex);
        else ApiUtils.responder(ex, 404, "{\"erro\":\"Rota nao encontrada\"}");
    }

    // ── Passo 1: busca usuário, gera OTP e envia e-mail ───────────────────────

    private void solicitar(HttpExchange ex) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String login = b.getOrDefault("login", "").trim();
        if (login.isEmpty()) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"login obrigatorio\"}"); return;
        }

        Optional<Funcionario> opt = svc.buscarPorLoginOuEmail(login);
        if (opt.isEmpty()) {
            ApiUtils.responder(ex, 404, "{\"erro\":\"Usuario nao encontrado ou inativo\"}"); return;
        }

        Funcionario f = opt.get();
        if (f.getEmail() == null || f.getEmail().trim().isEmpty()) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"Este usuario nao possui e-mail cadastrado. Contate o administrador.\"}");
            return;
        }
        if (!EmailService.estaConfigurado()) {
            ApiUtils.responder(ex, 503, "{\"erro\":\"Servico de e-mail nao configurado. Contate o administrador.\"}");
            return;
        }

        String codigo = String.format("%06d", new Random().nextInt(1_000_000));
        long   expMs  = System.currentTimeMillis() + 10L * 60 * 1_000;
        svc.salvarCodigoReset(f.getId(), codigo, expMs);

        try {
            EmailService.enviar(
                f.getEmail().trim(),
                "Código de verificação — Sistema",
                "Seu código de verificação é: " + codigo + "\n\n"
                + "Este código é válido por 10 minutos.\n"
                + "Se você não solicitou a redefinição de senha, ignore este e-mail."
            );
        } catch (Exception e) {
            ApiUtils.responder(ex, 500, "{\"erro\":\"Falha ao enviar e-mail: " + ApiUtils.esc(e.getMessage()) + "\"}");
            return;
        }

        String emailMascarado = mascarEmail(f.getEmail().trim());
        ApiUtils.responder(ex, 200,
            "{\"ok\":true,\"id\":" + f.getId() + ",\"email_mascarado\":\"" + ApiUtils.esc(emailMascarado) + "\"}");
    }

    // ── Passo 2: valida o código OTP ──────────────────────────────────────────

    private void verificar(HttpExchange ex) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        int    id     = parseId(b.getOrDefault("id", "0"));
        String codigo = b.getOrDefault("codigo", "").trim();

        if (id <= 0 || codigo.length() != 6) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"Dados invalidos\"}"); return;
        }
        if (!svc.validarCodigo(id, codigo)) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"Codigo invalido ou expirado\"}"); return;
        }
        ApiUtils.responder(ex, 200, "{\"ok\":true}");
    }

    // ── Passo 3: redefine a senha ─────────────────────────────────────────────

    private void confirmar(HttpExchange ex) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        int    id        = parseId(b.getOrDefault("id", "0"));
        String novaSenha = b.getOrDefault("nova_senha", "").trim();

        if (id <= 0) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"id invalido\"}"); return;
        }
        if (novaSenha.length() < 4) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"Senha deve ter ao menos 4 caracteres\"}"); return;
        }
        boolean ok = svc.redefinirSenha(id, novaSenha);
        if (ok) ApiUtils.responder(ex, 200, "{\"ok\":true}");
        else     ApiUtils.responder(ex, 404, "{\"erro\":\"Usuario nao encontrado\"}");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String mascarEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) return "*@" + email.substring(Math.min(at + 1, email.length()));
        return email.charAt(0) + "*****" + email.substring(at);
    }

    private static int parseId(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }
}
