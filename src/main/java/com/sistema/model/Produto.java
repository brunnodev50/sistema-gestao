package com.sistema.model;

public class Produto {
    private int    id;
    private String codigo;
    private String nome;
    private String descricao;
    private String categoria;
    private String unidade;
    private double precoCusto;
    private double precoVenda;
    private double estoqueAtual;
    private double estoqueMinimo;
    private String status;
    private byte[] imagem;

    public Produto(int id, String codigo, String nome, String descricao, String categoria,
                   String unidade, double precoCusto, double precoVenda,
                   double estoqueAtual, double estoqueMinimo, String status, byte[] imagem) {
        this.id            = id;
        this.codigo        = codigo;
        this.nome          = nome;
        this.descricao     = descricao;
        this.categoria     = categoria;
        this.unidade       = unidade;
        this.precoCusto    = precoCusto;
        this.precoVenda    = precoVenda;
        this.estoqueAtual  = estoqueAtual;
        this.estoqueMinimo = estoqueMinimo;
        this.status        = status;
        this.imagem        = imagem;
    }

    public int    getId()                     { return id; }
    public String getCodigo()                 { return codigo; }
    public void   setCodigo(String v)         { codigo = v; }
    public String getNome()                   { return nome; }
    public void   setNome(String v)           { nome = v; }
    public String getDescricao()              { return descricao; }
    public void   setDescricao(String v)      { descricao = v; }
    public String getCategoria()              { return categoria; }
    public void   setCategoria(String v)      { categoria = v; }
    public String getUnidade()                { return unidade; }
    public void   setUnidade(String v)        { unidade = v; }
    public double getPrecoCusto()             { return precoCusto; }
    public void   setPrecoCusto(double v)     { precoCusto = v; }
    public double getPrecoVenda()             { return precoVenda; }
    public void   setPrecoVenda(double v)     { precoVenda = v; }
    public double getEstoqueAtual()           { return estoqueAtual; }
    public void   setEstoqueAtual(double v)   { estoqueAtual = v; }
    public double getEstoqueMinimo()          { return estoqueMinimo; }
    public void   setEstoqueMinimo(double v)  { estoqueMinimo = v; }
    public String getStatus()                 { return status; }
    public void   setStatus(String v)         { status = v; }
    public byte[] getImagem()                 { return imagem; }
    public void   setImagem(byte[] v)         { imagem = v; }
}
