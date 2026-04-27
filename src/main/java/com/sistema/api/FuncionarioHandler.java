package com.sistema.api;

import com.sistema.model.Funcionario;
import com.sistema.service.FuncionarioService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FuncionarioHandler implements HttpHandler {

    private final FuncionarioService svc = new FuncionarioService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }

        String   path  = ex.getRequestURI().getPath();
        String[] pts   = path.split("/");
        boolean  temId = pts.length >= 4 && !pts[3].isEmpty();
        int      id    = temId ? parseId(pts[3]) : -1;

        switch (method) {
            case "GET"  -> listar(ex);
            case "POST" -> criar(ex);
            case "PUT"  -> { if (temId) atualizar(ex, id);
                             else ApiUtils.responder(ex, 400, "{\"erro\":\"id obrigatorio\"}"); }
            default     -> ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}");
        }
    }

    private void listar(HttpExchange ex) throws IOException {
        List<Funcionario> lista = svc.listarTodos();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(lista.get(i)));
        }
        sb.append("]");
        ApiUtils.responder(ex, 200, sb.toString());
    }

    private void criar(HttpExchange ex) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String nome = b.getOrDefault("nome", "").trim();
        if (nome.isEmpty()) { ApiUtils.responder(ex, 400, "{\"erro\":\"nome obrigatorio\"}"); return; }
        String loginUsuario = b.getOrDefault("login_usuario", "").trim();
        String loginSenha   = b.getOrDefault("login_senha",   "").trim();
        if (loginUsuario.isEmpty() || loginSenha.isEmpty()) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"login e senha obrigatorios\"}"); return;
        }
        try {
            Funcionario f = svc.cadastrar(
                b.getOrDefault("tipo",      "Pessoa Física"),
                nome,
                b.getOrDefault("documento", ""),
                b.getOrDefault("ie",        ""),
                b.getOrDefault("matricula", ""),
                b.getOrDefault("email",     ""),
                b.getOrDefault("celular",   ""),
                "true".equalsIgnoreCase(b.getOrDefault("celular_wpp", "false")),
                loginUsuario, loginSenha,
                b.getOrDefault("categoria", "Vendedor"),
                b.getOrDefault("sexo",      "M"),
                b.getOrDefault("status",    "Ativo")
            );
            ApiUtils.responder(ex, 201, toJson(f));
        } catch (Exception e) {
            ApiUtils.responder(ex, 500, "{\"erro\":\"" + ApiUtils.esc(e.getMessage()) + "\"}");
        }
    }

    private void atualizar(HttpExchange ex, int id) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String nome = b.getOrDefault("nome", "").trim();
        if (nome.isEmpty()) { ApiUtils.responder(ex, 400, "{\"erro\":\"nome obrigatorio\"}"); return; }

        // Se senha não informada, mantém a atual
        String loginSenha = b.getOrDefault("login_senha", "").trim();
        if (loginSenha.isEmpty()) {
            Optional<Funcionario> atual = svc.buscarPorId(id);
            loginSenha = atual.map(Funcionario::getLoginSenha).orElse("");
        }

        boolean ok = svc.atualizar(
            id,
            b.getOrDefault("tipo",          "Pessoa Física"),
            nome,
            b.getOrDefault("documento",     ""),
            b.getOrDefault("ie",            ""),
            b.getOrDefault("matricula",     ""),
            b.getOrDefault("email",         ""),
            b.getOrDefault("celular",       ""),
            "true".equalsIgnoreCase(b.getOrDefault("celular_wpp", "false")),
            b.getOrDefault("login_usuario", ""),
            loginSenha,
            b.getOrDefault("categoria",     "Vendedor"),
            b.getOrDefault("sexo",          "M"),
            b.getOrDefault("status",        "Ativo")
        );
        if (ok) ApiUtils.responder(ex, 200, "{\"ok\":true}");
        else    ApiUtils.responder(ex, 404, "{\"erro\":\"Funcionario nao encontrado\"}");
    }

    private int parseId(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    private String toJson(Funcionario f) {
        return String.format(
            "{\"id\":%d,\"tipo\":\"%s\",\"nome\":\"%s\",\"documento\":\"%s\"," +
            "\"ie\":\"%s\",\"matricula\":\"%s\",\"email\":\"%s\",\"celular\":\"%s\"," +
            "\"celular_wpp\":%b,\"login_usuario\":\"%s\",\"login_senha\":\"\"," +
            "\"categoria\":\"%s\",\"sexo\":\"%s\",\"status\":\"%s\"}",
            f.getId(),
            ApiUtils.esc(f.getTipo()),       ApiUtils.esc(f.getNome()),
            ApiUtils.esc(f.getDocumento()),  ApiUtils.esc(f.getIe()),
            ApiUtils.esc(f.getMatricula()),  ApiUtils.esc(f.getEmail()),
            ApiUtils.esc(f.getCelular()),    f.isCelularWhatsapp(),
            ApiUtils.esc(f.getLoginUsuario()),
            ApiUtils.esc(f.getCategoria()),  ApiUtils.esc(f.getSexo()),
            ApiUtils.esc(f.getStatus()));
    }
}
