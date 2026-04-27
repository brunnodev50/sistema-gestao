package com.sistema.api;

import com.sistema.model.Cliente;
import com.sistema.service.ClienteService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ClienteHandler implements HttpHandler {

    private final ClienteService svc = new ClienteService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }

        String path = ex.getRequestURI().getPath(); // /api/clientes  ou  /api/clientes/42
        String[] partes = path.split("/");
        boolean temId = partes.length >= 4 && !partes[3].isEmpty();
        int id = temId ? parseId(partes[3]) : -1;

        switch (method) {
            case "GET"  -> listar(ex);
            case "POST" -> criar(ex);
            case "PUT"  -> { if (temId) atualizar(ex, id); else ApiUtils.responder(ex, 400, "{\"erro\":\"id obrigatorio\"}"); }
            default     -> ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}");
        }
    }

    private void listar(HttpExchange ex) throws IOException {
        List<Cliente> clientes = svc.listarTodos();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < clientes.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(clientes.get(i)));
        }
        sb.append("]");
        ApiUtils.responder(ex, 200, sb.toString());
    }

    private void criar(HttpExchange ex) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String nome = b.getOrDefault("nome", "").trim();
        if (nome.isEmpty()) { ApiUtils.responder(ex, 400, "{\"erro\":\"nome obrigatorio\"}"); return; }

        Cliente c = svc.cadastrar(
            b.getOrDefault("tipo",       "Pessoa Física"),
            nome,
            b.getOrDefault("documento",  ""),
            b.getOrDefault("ie",         ""),
            b.getOrDefault("email",      ""),
            b.getOrDefault("tel_fixo",   ""),
            "true".equalsIgnoreCase(b.getOrDefault("tel_fixo_wpp", "false")),
            b.getOrDefault("celular",    ""),
            "true".equalsIgnoreCase(b.getOrDefault("celular_wpp",  "false")),
            b.getOrDefault("status",     "Ativo"),
            b.getOrDefault("observacao", "")
        );
        ApiUtils.responder(ex, 201, toJson(c));
    }

    private void atualizar(HttpExchange ex, int id) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String nome = b.getOrDefault("nome", "").trim();
        if (nome.isEmpty()) { ApiUtils.responder(ex, 400, "{\"erro\":\"nome obrigatorio\"}"); return; }

        boolean ok = svc.atualizar(
            id,
            b.getOrDefault("tipo",       "Pessoa Física"),
            nome,
            b.getOrDefault("documento",  ""),
            b.getOrDefault("ie",         ""),
            b.getOrDefault("email",      ""),
            b.getOrDefault("tel_fixo",   ""),
            "true".equalsIgnoreCase(b.getOrDefault("tel_fixo_wpp", "false")),
            b.getOrDefault("celular",    ""),
            "true".equalsIgnoreCase(b.getOrDefault("celular_wpp",  "false")),
            b.getOrDefault("status",     "Ativo"),
            b.getOrDefault("observacao", "")
        );
        if (ok) ApiUtils.responder(ex, 200, "{\"ok\":true}");
        else    ApiUtils.responder(ex, 404, "{\"erro\":\"Cliente nao encontrado\"}");
    }

    private int parseId(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    private String toJson(Cliente c) {
        return String.format(
            "{\"id\":%d,\"tipo\":\"%s\",\"nome\":\"%s\",\"documento\":\"%s\"," +
            "\"ie\":\"%s\",\"email\":\"%s\",\"tel_fixo\":\"%s\",\"tel_fixo_wpp\":%b," +
            "\"celular\":\"%s\",\"celular_wpp\":%b,\"status\":\"%s\",\"observacao\":\"%s\"}",
            c.getId(),
            ApiUtils.esc(c.getTipo()),    ApiUtils.esc(c.getNome()),
            ApiUtils.esc(c.getDocumento()), ApiUtils.esc(c.getIe()),
            ApiUtils.esc(c.getEmail()),   ApiUtils.esc(c.getTelFixo()),
            c.isTelFixoWhatsapp(),
            ApiUtils.esc(c.getCelular()), c.isCelularWhatsapp(),
            ApiUtils.esc(c.getStatus()), ApiUtils.esc(c.getObservacao())
        );
    }
}
