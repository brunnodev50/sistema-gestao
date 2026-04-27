package com.sistema.api;

import com.sistema.SessaoAtual;
import com.sistema.model.MovimentacaoEstoque;
import com.sistema.model.Produto;
import com.sistema.service.MovimentacaoService;
import com.sistema.service.ProdutoService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MovimentacaoHandler implements HttpHandler {

    private final MovimentacaoService svc     = new MovimentacaoService();
    private final ProdutoService      prodSvc = new ProdutoService();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }
        switch (method) {
            case "GET"  -> listar(ex);
            case "POST" -> registrar(ex);
            default     -> ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}");
        }
    }

    private void listar(HttpExchange ex) throws IOException {
        Map<String, String> q = parseQuery(ex.getRequestURI().getQuery());
        int produtoId = 0;
        try { produtoId = Integer.parseInt(q.getOrDefault("produto_id", "0")); } catch (Exception ignored) {}
        LocalDate ini = parseData(q.getOrDefault("data_ini", ""));
        LocalDate fim = parseData(q.getOrDefault("data_fim", ""));

        List<MovimentacaoEstoque> lista = svc.listar(produtoId, ini, fim);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(lista.get(i)));
        }
        sb.append("]");
        ApiUtils.responder(ex, 200, sb.toString());
    }

    private void registrar(HttpExchange ex) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));

        int produtoId = 0;
        try { produtoId = Integer.parseInt(b.getOrDefault("produto_id", "0")); } catch (Exception ignored) {}
        if (produtoId <= 0) { ApiUtils.responder(ex, 400, "{\"erro\":\"produto_id obrigatorio\"}"); return; }

        String tipo = b.getOrDefault("tipo", "").trim();
        if (!"Entrada".equals(tipo) && !"Saida".equals(tipo)) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"tipo deve ser Entrada ou Saida\"}"); return;
        }

        double quantidade = 0;
        try { quantidade = Double.parseDouble(b.getOrDefault("quantidade", "0")); } catch (Exception ignored) {}
        if (quantidade <= 0) { ApiUtils.responder(ex, 400, "{\"erro\":\"quantidade invalida\"}"); return; }

        Optional<Produto> prod = prodSvc.buscarPorId(produtoId);
        if (prod.isEmpty()) { ApiUtils.responder(ex, 404, "{\"erro\":\"Produto nao encontrado\"}"); return; }

        String operador = b.getOrDefault("operador", "").trim();
        if (!operador.isEmpty()) SessaoAtual.nome = operador;

        String motivo = b.getOrDefault("motivo", "Registro manual").trim();
        String obs    = b.getOrDefault("observacao", "").trim();

        try {
            svc.registrar(produtoId, prod.get().getNome(), tipo, quantidade, motivo, obs);
            ApiUtils.responder(ex, 201, "{\"ok\":true}");
        } catch (Exception e) {
            ApiUtils.responder(ex, 500, "{\"erro\":\"" + ApiUtils.esc(e.getMessage()) + "\"}");
        }
    }

    private LocalDate parseData(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return LocalDate.parse(s, FMT); } catch (Exception ignored) { return null; }
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) map.put(kv[0], kv[1]);
        }
        return map;
    }

    private String toJson(MovimentacaoEstoque m) {
        return String.format(java.util.Locale.US,
            "{\"id\":%d,\"data\":\"%s\",\"produto_id\":%d,\"produto_nome\":\"%s\"," +
            "\"tipo\":\"%s\",\"quantidade\":%.2f,\"motivo\":\"%s\"," +
            "\"operador\":\"%s\",\"observacao\":\"%s\"}",
            m.getId(),
            ApiUtils.esc(m.getData()),
            m.getProdutoId(),
            ApiUtils.esc(m.getProdutoNome()),
            ApiUtils.esc(m.getTipo()),
            m.getQuantidade(),
            ApiUtils.esc(m.getMotivo()),
            ApiUtils.esc(m.getOperador()),
            ApiUtils.esc(m.getObservacao()));
    }
}
