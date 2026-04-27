package com.sistema.model;

public class Fornecedor {
    private int id;
    private String tipo;
    private String nome;
    private String documento;
    private String ie;
    private String email;
    private String telFixo;
    private boolean telFixoWhatsapp;
    private String celular;
    private boolean celularWhatsapp;
    private String status;
    private String observacao;

    public Fornecedor(int id, String tipo, String nome, String documento, String ie,
                      String email, String telFixo, boolean telFixoWhatsapp,
                      String celular, boolean celularWhatsapp,
                      String status, String observacao) {
        this.id              = id;
        this.tipo            = tipo;
        this.nome            = nome;
        this.documento       = documento;
        this.ie              = ie;
        this.email           = email;
        this.telFixo         = telFixo;
        this.telFixoWhatsapp = telFixoWhatsapp;
        this.celular         = celular;
        this.celularWhatsapp = celularWhatsapp;
        this.status          = status;
        this.observacao      = observacao;
    }

    public int     getId()                        { return id; }
    public String  getTipo()                      { return tipo; }
    public void    setTipo(String v)              { tipo = v; }
    public String  getNome()                      { return nome; }
    public void    setNome(String v)              { nome = v; }
    public String  getDocumento()                 { return documento; }
    public void    setDocumento(String v)         { documento = v; }
    public String  getIe()                        { return ie; }
    public void    setIe(String v)                { ie = v; }
    public String  getEmail()                     { return email; }
    public void    setEmail(String v)             { email = v; }
    public String  getTelFixo()                   { return telFixo; }
    public void    setTelFixo(String v)           { telFixo = v; }
    public boolean isTelFixoWhatsapp()            { return telFixoWhatsapp; }
    public void    setTelFixoWhatsapp(boolean v)  { telFixoWhatsapp = v; }
    public String  getCelular()                   { return celular; }
    public void    setCelular(String v)           { celular = v; }
    public boolean isCelularWhatsapp()            { return celularWhatsapp; }
    public void    setCelularWhatsapp(boolean v)  { celularWhatsapp = v; }
    public String  getStatus()                    { return status; }
    public void    setStatus(String v)            { status = v; }
    public String  getObservacao()                { return observacao; }
    public void    setObservacao(String v)        { observacao = v; }
}
