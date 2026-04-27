package com.sistema.api;

import com.sistema.model.ItemCarrinho;
import com.sistema.model.ItemVenda;
import com.sistema.model.Venda;
import com.sistema.service.VendaService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VendaHandler implements HttpHandler {

    private final VendaService svc = new VendaService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }

        String   path     = ex.getRequestURI().getPath();
        String[] pts      = path.split("/");
        boolean  temId    = pts.length >= 4 && !pts[3].isEmpty();
        int      id       = temId ? parseId(pts[3]) : -1;
        boolean  cancelar = pts.length >= 5 && "cancelar".equals(pts[4]);

        switch (method) {
            case "GET"  -> { if (temId) detalhar(ex, id); else listar(ex); }
            case "POST" -> { if (temId && cancelar) cancelar(ex, id); else criar(ex); }
            default     -> ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}");
        }
    }

    // ── GET /api/vendas ───────────────────────────────────────────────────────

    private void listar(HttpExchange ex) throws IOException {
        List<Venda> lista = svc.listarVendas(null, null, null, null);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(lista.get(i)));
        }
        sb.append("]");
        ApiUtils.responder(ex, 200, sb.toString());
    }

    // ── GET /api/vendas/{id} ─────────────────────────────────────────────────

    private void detalhar(HttpExchange ex, int id) throws IOException {
        Venda v = svc.listarVendas(null, null, null, null)
                     .stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (v == null) { ApiUtils.responder(ex, 404, "{\"erro\":\"Venda nao encontrada\"}"); return; }

        List<ItemVenda> itens = svc.buscarItens(id);
        StringBuilder sbItens = new StringBuilder("[");
        for (int i = 0; i < itens.size(); i++) {
            if (i > 0) sbItens.append(",");
            sbItens.append(itemToJson(itens.get(i)));
        }
        sbItens.append("]");
        ApiUtils.responder(ex, 200, toJsonComItens(v, sbItens.toString()));
    }

    // ── POST /api/vendas ──────────────────────────────────────────────────────

    private void criar(HttpExchange ex) throws IOException {
        String raw = ApiUtils.lerCorpo(ex);

        List<ItemCarrinho> itens = parseItens(raw);
        if (itens.isEmpty()) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"itens obrigatorio\"}");
            return;
        }

        String semItens    = removerItensDoJson(raw);
        Map<String, String> b = ApiUtils.parseJson(semItens);

        double descontoPct = parseDouble(b.getOrDefault("desconto_pct", "0"));
        String pagamento   = b.getOrDefault("pagamento",    "Dinheiro");
        String operador    = b.getOrDefault("operador",     "");
        int    clienteId   = parseInt(b.getOrDefault("cliente_id",   "0"));
        String clienteNome = b.getOrDefault("cliente_nome", "");
        String observacao  = b.getOrDefault("observacao",   "");

        try {
            svc.finalizar(itens, descontoPct, pagamento, operador, clienteId, clienteNome, observacao);
            double subtotal = itens.stream().mapToDouble(ItemCarrinho::getSubtotal).sum();
            double total    = subtotal * (1.0 - descontoPct / 100.0);
            ApiUtils.responder(ex, 201, String.format(Locale.US, "{\"ok\":true,\"total\":%.2f}", total));
        } catch (Exception e) {
            ApiUtils.responder(ex, 500, "{\"erro\":\"" + ApiUtils.esc(e.getMessage()) + "\"}");
        }
    }

    // ── POST /api/vendas/{id}/cancelar ────────────────────────────────────────

    private void cancelar(HttpExchange ex, int id) throws IOException {
        try {
            svc.cancelar(id);
            ApiUtils.responder(ex, 200, "{\"ok\":true}");
        } catch (Exception e) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"" + ApiUtils.esc(e.getMessage()) + "\"}");
        }
    }

    // ── JSON helpers ──────────────────────────────────────────────────────────

    private List<ItemCarrinho> parseItens(String raw) {
        List<ItemCarrinho> result = new ArrayList<>();
        int idx = raw.indexOf("\"itens\"");
        if (idx < 0) return result;
        int open = raw.indexOf('[', idx);
        if (open < 0) return result;

        int i = open + 1;
        while (i < raw.length()) {
            // skip whitespace and commas
            while (i < raw.length() && (raw.charAt(i) == ',' || raw.charAt(i) == ' '
                    || raw.charAt(i) == '\n' || raw.charAt(i) == '\r')) i++;
            if (i >= raw.length() || raw.charAt(i) == ']') break;

            int objStart = raw.indexOf('{', i);
            if (objStart < 0) break;

            // find matching }
            int depth = 0, j = objStart, objEnd = -1;
            for (; j < raw.length(); j++) {
                if (raw.charAt(j) == '{') depth++;
                else if (raw.charAt(j) == '}') { depth--; if (depth == 0) { objEnd = j; break; } }
            }
            if (objEnd < 0) break;

            String obj = raw.substring(objStart, objEnd + 1);
            Map<String, String> m = ApiUtils.parseJson(obj);

            int    produtoId = parseInt(m.getOrDefault("produto_id", "0"));
            double quantidade = parseDouble(m.getOrDefault("quantidade", "1"));
            double precoUnit  = parseDouble(m.getOrDefault("preco_unit", "0"));
            String nome       = m.getOrDefault("nome", "");
            double estoque    = parseDouble(m.getOrDefault("estoque", "9999"));

            if (produtoId > 0) {
                result.add(new ItemCarrinho(produtoId, nome, precoUnit, quantidade, estoque));
            }
            i = objEnd + 1;
        }
        return result;
    }

    private String removerItensDoJson(String raw) {
        int idx = raw.indexOf("\"itens\"");
        if (idx < 0) return raw;
        int open = raw.indexOf('[', idx);
        if (open < 0) return raw;

        int depth = 0, close = -1;
        for (int i = open; i < raw.length(); i++) {
            if (raw.charAt(i) == '[') depth++;
            else if (raw.charAt(i) == ']') { depth--; if (depth == 0) { close = i; break; } }
        }
        if (close < 0) return raw;

        String before = raw.substring(0, idx).replaceAll(",\\s*$", "");
        String after  = raw.substring(close + 1).replaceAll("^\\s*,", "");
        return before + after;
    }

    private String itemToJson(ItemVenda it) {
        return String.format(Locale.US,
            "{\"id\":%d,\"produto_id\":%d,\"produto_nome\":\"%s\"," +
            "\"quantidade\":%.2f,\"preco_unitario\":%.2f,\"subtotal\":%.2f}",
            it.getId(), it.getProdutoId(), ApiUtils.esc(it.getProdutoNome()),
            it.getQuantidade(), it.getPrecoUnitario(), it.getSubtotal());
    }

    private String toJsonComItens(Venda v, String itensJson) {
        return String.format(Locale.US,
            "{\"id\":%d,\"data\":\"%s\",\"operador\":\"%s\",\"cliente_id\":%d," +
            "\"cliente_nome\":\"%s\",\"subtotal\":%.2f,\"desconto\":%.2f," +
            "\"total\":%.2f,\"pagamento\":\"%s\",\"status\":\"%s\",\"observacao\":\"%s\"," +
            "\"itens\":%s}",
            v.getId(),          ApiUtils.esc(v.getData()),
            ApiUtils.esc(v.getOperador()),    v.getClienteId(),
            ApiUtils.esc(v.getClienteNome()), v.getSubtotal(),
            v.getDesconto(),    v.getTotal(),
            ApiUtils.esc(v.getPagamento()),   ApiUtils.esc(v.getStatus()),
            ApiUtils.esc(v.getObservacao()),  itensJson);
    }

    private String toJson(Venda v) {
        return String.format(Locale.US,
            "{\"id\":%d,\"data\":\"%s\",\"operador\":\"%s\",\"cliente_id\":%d," +
            "\"cliente_nome\":\"%s\",\"subtotal\":%.2f,\"desconto\":%.2f," +
            "\"total\":%.2f,\"pagamento\":\"%s\",\"status\":\"%s\",\"observacao\":\"%s\"}",
            v.getId(),          ApiUtils.esc(v.getData()),
            ApiUtils.esc(v.getOperador()),   v.getClienteId(),
            ApiUtils.esc(v.getClienteNome()), v.getSubtotal(),
            v.getDesconto(),    v.getTotal(),
            ApiUtils.esc(v.getPagamento()),  ApiUtils.esc(v.getStatus()),
            ApiUtils.esc(v.getObservacao()));
    }

    private int parseId(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.trim().replace(",", ".")); } catch (Exception e) { return 0; }
    }
}
