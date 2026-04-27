package com.sistema.api;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class ApiServer {

    private static final int PORT = 8080;

    public static void iniciar() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            server.createContext("/api/login",         new AuthHandler());
            server.createContext("/api/clientes",      new ClienteHandler());
            server.createContext("/api/produtos",      new ProdutoHandler());
            server.createContext("/api/fornecedores",  new FornecedorHandler());
            server.createContext("/api/vendas",        new VendaHandler());
            server.createContext("/api/funcionarios",  new FuncionarioHandler());
            server.createContext("/api/movimentacoes", new MovimentacaoHandler());
            server.createContext("/api/relatorios",    new RelatorioHandler());
            server.createContext("/api/reset",         new ResetSenhaHandler());
            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            System.out.println("API REST iniciada na porta " + PORT);
        } catch (IOException e) {
            System.err.println("Falha ao iniciar API REST: " + e.getMessage());
        }
    }
}
