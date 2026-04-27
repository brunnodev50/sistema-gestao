package com.sistema.model;

public class Funcionario {
    private int id;
    private String tipo;
    private String nome;
    private String documento;
    private String ie;
    private String matricula;
    private String email;
    private String celular;
    private boolean celularWhatsapp;
    private String loginUsuario;
    private String loginSenha;
    private String categoria;
    private String sexo;
    private String status;
    private byte[] foto;

    public Funcionario(int id, String tipo, String nome, String documento, String ie,
                       String matricula, String email, String celular, boolean celularWhatsapp,
                       String loginUsuario, String loginSenha, String categoria,
                       String sexo, String status) {
        this(id, tipo, nome, documento, ie, matricula, email, celular, celularWhatsapp,
             loginUsuario, loginSenha, categoria, sexo, status, null);
    }

    public Funcionario(int id, String tipo, String nome, String documento, String ie,
                       String matricula, String email, String celular, boolean celularWhatsapp,
                       String loginUsuario, String loginSenha, String categoria,
                       String sexo, String status, byte[] foto) {
        this.id              = id;
        this.tipo            = tipo;
        this.nome            = nome;
        this.documento       = documento;
        this.ie              = ie;
        this.matricula       = matricula;
        this.email           = email;
        this.celular         = celular;
        this.celularWhatsapp = celularWhatsapp;
        this.loginUsuario    = loginUsuario;
        this.loginSenha      = loginSenha;
        this.categoria       = categoria;
        this.sexo            = sexo;
        this.status          = status;
        this.foto            = foto;
    }

    public int     getId()                   { return id; }
    public String  getTipo()                 { return tipo; }
    public void    setTipo(String v)         { tipo = v; }
    public String  getNome()                 { return nome; }
    public void    setNome(String v)         { nome = v; }
    public String  getDocumento()            { return documento; }
    public void    setDocumento(String v)    { documento = v; }
    public String  getIe()                   { return ie; }
    public void    setIe(String v)           { ie = v; }
    public String  getMatricula()            { return matricula; }
    public void    setMatricula(String v)    { matricula = v; }
    public String  getEmail()                { return email; }
    public void    setEmail(String v)        { email = v; }
    public String  getCelular()              { return celular; }
    public void    setCelular(String v)      { celular = v; }
    public boolean isCelularWhatsapp()       { return celularWhatsapp; }
    public void    setCelularWhatsapp(boolean v) { celularWhatsapp = v; }
    public String  getLoginUsuario()         { return loginUsuario; }
    public void    setLoginUsuario(String v) { loginUsuario = v; }
    public String  getLoginSenha()           { return loginSenha; }
    public void    setLoginSenha(String v)   { loginSenha = v; }
    public String  getCategoria()            { return categoria; }
    public void    setCategoria(String v)    { categoria = v; }
    public String  getSexo()                 { return sexo; }
    public void    setSexo(String v)         { sexo = v; }
    public String  getStatus()               { return status; }
    public void    setStatus(String v)       { status = v; }
    public byte[]  getFoto()                 { return foto; }
    public void    setFoto(byte[] v)         { foto = v; }
}
