package com.sistema.api;

import com.sistema.model.Produto;
import com.sistema.model.Venda;
import com.sistema.service.ProdutoService;
import com.sistema.service.VendaService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RelatorioHandler implements HttpHandler {

    private final ProdutoService prodSvc  = new ProdutoService();
    private final VendaService   vendaSvc = new VendaService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }
        if (!"GET".equals(method)) { ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}"); return; }

        String path = ex.getRequestURI().getPath();
        if (path.endsWith("/estoque"))    relatorioEstoque(ex);
        else if (path.endsWith("/financeiro")) relatorioFinanceiro(ex);
        else ApiUtils.responder(ex, 404, "{\"erro\":\"Rota nao encontrada\"}");
    }

    // ── Estoque ───────────────────────────────────────────────────────────────

    private void relatorioEstoque(HttpExchange ex) throws IOException {
        Map<String, String> q = parseQuery(ex.getRequestURI().getQuery());
        boolean apenasAbaixo = "true".equalsIgnoreCase(q.getOrDefault("abaixo", "false"));

        List<Produto> todos = prodSvc.listarTodos();
        long total   = todos.size();
        long critico = todos.stream().filter(p -> p.getEstoqueAtual() == 0).count();
        long atencao = todos.stream().filter(
                p -> p.getEstoqueAtual() > 0 && p.getEstoqueAtual() <= p.getEstoqueMinimo()).count();
        long ok      = total - critico - atencao;

        List<Produto> lista = apenasAbaixo ? prodSvc.listarAbaixoDoMinimo() : todos;

        StringBuilder itens = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) itens.append(",");
            Produto p = lista.get(i);
            String sit;
            if (p.getEstoqueAtual() == 0)                         sit = "Critico";
            else if (p.getEstoqueAtual() <= p.getEstoqueMinimo()) sit = "Atencao";
            else                                                   sit = "OK";
            itens.append(String.format(java.util.Locale.US,
                "{\"id\":%d,\"codigo\":\"%s\",\"nome\":\"%s\",\"categoria\":\"%s\"," +
                "\"unidade\":\"%s\",\"estoque_atual\":%.2f,\"estoque_minimo\":%.2f," +
                "\"preco_venda\":%.2f,\"status\":\"%s\",\"situacao\":\"%s\"}",
                p.getId(),
                ApiUtils.esc(p.getCodigo()), ApiUtils.esc(p.getNome()),
                ApiUtils.esc(p.getCategoria()), ApiUtils.esc(p.getUnidade()),
                p.getEstoqueAtual(), p.getEstoqueMinimo(),
                p.getPrecoVenda(), ApiUtils.esc(p.getStatus()), sit));
        }
        itens.append("]");

        String json = String.format(
            "{\"total\":%d,\"ok\":%d,\"atencao\":%d,\"critico\":%d,\"produtos\":%s}",
            total, ok, atencao, critico, itens);
        ApiUtils.responder(ex, 200, json);
    }

    // ── Financeiro ────────────────────────────────────────────────────────────

    private void relatorioFinanceiro(HttpExchange ex) throws IOException {
        Map<String, String> q = parseQuery(ex.getRequestURI().getQuery());
        String periodo  = q.getOrDefault("periodo", "mes");
        String dataIniS = q.getOrDefault("data_ini", "");
        String dataFimS = q.getOrDefault("data_fim", "");

        LocalDate[] range = obterPeriodo(periodo, dataIniS, dataFimS);
        List<Venda> todas = vendaSvc.listarVendas("", "", range[0], range[1]);
        List<Venda> vendas = todas.stream()
                .filter(v -> !"Cancelada".equals(v.getStatus()))
                .collect(Collectors.toList());

        long   num   = vendas.size();
        double bruto = vendas.stream().mapToDouble(Venda::getSubtotal).sum();
        double desc  = vendas.stream().mapToDouble(Venda::getDesconto).sum();
        double liq   = vendas.stream().mapToDouble(Venda::getTotal).sum();

        Map<String, double[]> byPag = new LinkedHashMap<>();
        for (Venda v : vendas) {
            String pag = v.getPagamento() == null || v.getPagamento().isEmpty() ? "—" : v.getPagamento();
            byPag.computeIfAbsent(pag, k -> new double[]{0, 0});
            byPag.get(pag)[0]++;
            byPag.get(pag)[1] += v.getTotal();
        }

        StringBuilder pagamentos = new StringBuilder("[");
        boolean first = true;
        for (Map.Entry<String, double[]> e : byPag.entrySet()) {
            if (!first) pagamentos.append(",");
            first = false;
            double pct = liq > 0 ? (e.getValue()[1] / liq * 100) : 0;
            pagamentos.append(String.format(java.util.Locale.US,
                "{\"pagamento\":\"%s\",\"qtd\":%d,\"total\":%.2f,\"pct\":%.1f}",
                ApiUtils.esc(e.getKey()),
                (int) e.getValue()[0],
                e.getValue()[1],
                pct));
        }
        pagamentos.append("]");

        String json = String.format(java.util.Locale.US,
            "{\"num_vendas\":%d,\"bruto\":%.2f,\"descontos\":%.2f,\"liquido\":%.2f,\"pagamentos\":%s}",
            num, bruto, desc, liq, pagamentos);
        ApiUtils.responder(ex, 200, json);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private LocalDate[] obterPeriodo(String periodo, String iniS, String fimS) {
        LocalDate hoje = LocalDate.now();
        return switch (periodo) {
            case "hoje"    -> new LocalDate[]{hoje, hoje};
            case "semana"  -> new LocalDate[]{hoje.with(DayOfWeek.MONDAY), hoje};
            case "ano"     -> new LocalDate[]{hoje.withDayOfYear(1), hoje};
            case "custom"  -> new LocalDate[]{parseData(iniS), parseData(fimS)};
            default        -> new LocalDate[]{hoje.withDayOfMonth(1), hoje};
        };
    }

    private LocalDate parseData(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return LocalDate.parse(s, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
        catch (Exception ignored) { return null; }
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
}
