package com.sistema.api;

import com.sistema.model.Produto;
import com.sistema.service.ProdutoService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProdutoHandler implements HttpHandler {

    private final ProdutoService svc = new ProdutoService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }

        String path   = ex.getRequestURI().getPath();
        String[] pts  = path.split("/");
        boolean temId = pts.length >= 4 && !pts[3].isEmpty();
        int id        = temId ? parseId(pts[3]) : -1;

        switch (method) {
            case "GET"  -> listar(ex);
            case "POST" -> criar(ex);
            case "PUT"  -> { if (temId) atualizar(ex, id); else ApiUtils.responder(ex, 400, "{\"erro\":\"id obrigatorio\"}"); }
            default     -> ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}");
        }
    }

    private void listar(HttpExchange ex) throws IOException {
        List<Produto> produtos = svc.listarTodos();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < produtos.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(produtos.get(i)));
        }
        sb.append("]");
        ApiUtils.responder(ex, 200, sb.toString());
    }

    private void criar(HttpExchange ex) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String nome = b.getOrDefault("nome", "").trim();
        if (nome.isEmpty()) { ApiUtils.responder(ex, 400, "{\"erro\":\"nome obrigatorio\"}"); return; }

        byte[] imagem = decodeImagem(b.getOrDefault("imagem_base64", ""));
        Produto p = svc.cadastrar(
            b.getOrDefault("codigo",    ""),
            nome,
            b.getOrDefault("descricao", ""),
            b.getOrDefault("categoria", ""),
            b.getOrDefault("unidade",   "UN"),
            parseDouble(b.getOrDefault("preco_custo",   "0")),
            parseDouble(b.getOrDefault("preco_venda",   "0")),
            parseDouble(b.getOrDefault("estoque_atual", "0")),
            parseDouble(b.getOrDefault("estoque_minimo","0")),
            "Ativo", imagem
        );
        ApiUtils.responder(ex, 201, toJson(p));
    }

    private void atualizar(HttpExchange ex, int id) throws IOException {
        Map<String, String> b = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String nome = b.getOrDefault("nome", "").trim();
        if (nome.isEmpty()) { ApiUtils.responder(ex, 400, "{\"erro\":\"nome obrigatorio\"}"); return; }

        byte[] imagem = decodeImagem(b.getOrDefault("imagem_base64", ""));
        boolean ok = svc.atualizar(
            id,
            b.getOrDefault("codigo",    ""),
            nome,
            b.getOrDefault("descricao", ""),
            b.getOrDefault("categoria", ""),
            b.getOrDefault("unidade",   "UN"),
            parseDouble(b.getOrDefault("preco_custo",   "0")),
            parseDouble(b.getOrDefault("preco_venda",   "0")),
            parseDouble(b.getOrDefault("estoque_atual", "0")),
            parseDouble(b.getOrDefault("estoque_minimo","0")),
            b.getOrDefault("status",    "Ativo"),
            imagem.length > 0 ? imagem : null
        );
        if (ok) ApiUtils.responder(ex, 200, "{\"ok\":true}");
        else    ApiUtils.responder(ex, 404, "{\"erro\":\"Produto nao encontrado\"}");
    }

    private byte[] decodeImagem(String b64) {
        if (b64 == null || b64.isEmpty()) return new byte[0];
        try { return Base64.getDecoder().decode(b64); }
        catch (IllegalArgumentException e) { return new byte[0]; }
    }

    private int parseId(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.replace(",", ".")); }
        catch (NumberFormatException e) { return 0.0; }
    }

    private String toJson(Produto p) {
        String imgB64 = p.getImagem() != null && p.getImagem().length > 0
            ? Base64.getEncoder().encodeToString(p.getImagem()) : "";
        return String.format(Locale.US,
            "{\"id\":%d,\"codigo\":\"%s\",\"nome\":\"%s\",\"descricao\":\"%s\"," +
            "\"categoria\":\"%s\",\"unidade\":\"%s\"," +
            "\"preco_custo\":%.2f,\"preco_venda\":%.2f," +
            "\"estoque_atual\":%.2f,\"estoque_minimo\":%.2f," +
            "\"status\":\"%s\",\"imagem_base64\":\"%s\"}",
            p.getId(),
            ApiUtils.esc(p.getCodigo()),    ApiUtils.esc(p.getNome()),
            ApiUtils.esc(p.getDescricao()), ApiUtils.esc(p.getCategoria()),
            ApiUtils.esc(p.getUnidade()),
            p.getPrecoCusto(), p.getPrecoVenda(),
            p.getEstoqueAtual(), p.getEstoqueMinimo(),
            ApiUtils.esc(p.getStatus()), imgB64
        );
    }
}
