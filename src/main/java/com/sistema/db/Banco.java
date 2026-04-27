package com.sistema.db;

import java.sql.*;

public class Banco {
    private static final String URL = "jdbc:sqlite:sistema.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver SQLite não encontrado", e);
        }
    }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializar() {
        try (Connection con = conectar(); Statement st = con.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS clientes (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  tipo TEXT, nome TEXT, documento TEXT, ie TEXT," +
                "  email TEXT, tel_fixo TEXT, tel_fixo_wpp INTEGER," +
                "  celular TEXT, celular_wpp INTEGER," +
                "  status TEXT, observacao TEXT" +
                ")"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS funcionarios (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  tipo TEXT, nome TEXT, documento TEXT, ie TEXT," +
                "  matricula TEXT, email TEXT, celular TEXT, celular_wpp INTEGER," +
                "  login_usuario TEXT, login_senha TEXT," +
                "  categoria TEXT, sexo TEXT, status TEXT" +
                ")"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fornecedores (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  tipo TEXT, nome TEXT, documento TEXT, ie TEXT," +
                "  email TEXT, tel_fixo TEXT, tel_fixo_wpp INTEGER," +
                "  celular TEXT, celular_wpp INTEGER," +
                "  status TEXT, observacao TEXT" +
                ")"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS produtos (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  codigo TEXT, nome TEXT, descricao TEXT, categoria TEXT, unidade TEXT," +
                "  preco_custo REAL, preco_venda REAL," +
                "  estoque_atual REAL, estoque_minimo REAL, status TEXT" +
                ")"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS vendas (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  data TEXT, operador TEXT," +
                "  subtotal REAL, desconto REAL, total REAL," +
                "  pagamento TEXT, status TEXT" +
                ")"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS itens_venda (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  venda_id INTEGER, produto_id INTEGER, produto_nome TEXT," +
                "  quantidade REAL, preco_unitario REAL, subtotal REAL" +
                ")"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS movimentacoes_estoque (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  data TEXT, produto_id INTEGER, produto_nome TEXT," +
                "  tipo TEXT, quantidade REAL, motivo TEXT," +
                "  operador TEXT, observacao TEXT" +
                ")"
            );

            // Adiciona colunas em vendas (suporte a bancos antigos)
            try { st.executeUpdate("ALTER TABLE vendas ADD COLUMN cliente_id   INTEGER DEFAULT 0");  } catch (SQLException ignored) {}
            try { st.executeUpdate("ALTER TABLE vendas ADD COLUMN cliente_nome TEXT    DEFAULT ''"); } catch (SQLException ignored) {}
            try { st.executeUpdate("ALTER TABLE vendas ADD COLUMN observacao   TEXT    DEFAULT ''"); } catch (SQLException ignored) {}
            try { st.executeUpdate("ALTER TABLE produtos ADD COLUMN imagem BLOB");                } catch (SQLException ignored) {}
            try { st.executeUpdate("ALTER TABLE funcionarios ADD COLUMN foto BLOB"); } catch (SQLException ignored) {}
            try { st.executeUpdate("ALTER TABLE funcionarios ADD COLUMN reset_codigo TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { st.executeUpdate("ALTER TABLE funcionarios ADD COLUMN reset_expiracao INTEGER DEFAULT 0"); } catch (SQLException ignored) {}

            // Cria o perfil admin na primeira execução
            ResultSet rs = st.executeQuery(
                "SELECT COUNT(*) FROM funcionarios WHERE login_usuario='admin'");
            if (rs.getInt(1) == 0) {
                st.executeUpdate(
                    "INSERT INTO funcionarios (tipo,nome,documento,ie,matricula,email," +
                    "celular,celular_wpp,login_usuario,login_senha,categoria,sexo,status)" +
                    " VALUES ('CPF','Administrador','','','','','',0,'admin','admin','Admin','Masculino','Ativo')"
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar banco de dados", e);
        }
    }
}
