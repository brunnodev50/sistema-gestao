package com.sistema.model;

public class MovimentacaoEstoque {
    private final int    id;
    private final String data;
    private final int    produtoId;
    private final String produtoNome;
    private final String tipo;
    private final double quantidade;
    private final String motivo;
    private final String operador;
    private final String observacao;

    public MovimentacaoEstoque(int id, String data, int produtoId, String produtoNome,
                                String tipo, double quantidade, String motivo,
                                String operador, String observacao) {
        this.id = id; this.data = data; this.produtoId = produtoId;
        this.produtoNome = produtoNome; this.tipo = tipo;
        this.quantidade = quantidade; this.motivo = motivo;
        this.operador = operador; this.observacao = observacao;
    }

    public int    getId()          { return id; }
    public String getData()        { return data; }
    public int    getProdutoId()   { return produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public String getTipo()        { return tipo; }
    public double getQuantidade()  { return quantidade; }
    public String getMotivo()      { return motivo; }
    public String getOperador()    { return operador; }
    public String getObservacao()  { return observacao; }
}
