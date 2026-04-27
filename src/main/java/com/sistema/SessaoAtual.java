package com.sistema;

public class SessaoAtual {
    public static String login    = "admin";
    public static String nome     = "Administrador";
    public static String categoria = "Admin";

    public static void iniciar(String login, String nome, String categoria) {
        SessaoAtual.login    = login;
        SessaoAtual.nome     = nome;
        SessaoAtual.categoria = categoria;
    }
}
