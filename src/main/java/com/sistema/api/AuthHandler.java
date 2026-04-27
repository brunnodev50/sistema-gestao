package com.sistema.api;

import com.sistema.model.Funcionario;
import com.sistema.service.FuncionarioService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class AuthHandler implements HttpHandler {

    private final FuncionarioService svc = new FuncionarioService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("OPTIONS".equals(method)) { ApiUtils.handleCors(ex); return; }
        if (!"POST".equals(method))   { ApiUtils.responder(ex, 405, "{\"erro\":\"Metodo nao permitido\"}"); return; }

        Map<String, String> body = ApiUtils.parseJson(ApiUtils.lerCorpo(ex));
        String usuario = body.getOrDefault("usuario", "");
        String senha   = body.getOrDefault("senha", "");

        if (usuario.isEmpty() || senha.isEmpty()) {
            ApiUtils.responder(ex, 400, "{\"erro\":\"usuario e senha obrigatorios\"}");
            return;
        }

        Optional<Funcionario> opt = svc.buscarPorLogin(usuario, senha);
        if (opt.isEmpty()) {
            ApiUtils.responder(ex, 401, "{\"erro\":\"Credenciais invalidas\"}");
            return;
        }

        Funcionario f = opt.get();
        String json = String.format(
            "{\"id\":%d,\"nome\":\"%s\",\"categoria\":\"%s\",\"login_usuario\":\"%s\"}",
            f.getId(), ApiUtils.esc(f.getNome()),
            ApiUtils.esc(f.getCategoria()), ApiUtils.esc(f.getLoginUsuario())
        );
        ApiUtils.responder(ex, 200, json);
    }
}
