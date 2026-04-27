package com.sistema.model;

public class ItemVenda {
    private final int    id;
    private final int    vendaId;
    private final int    produtoId;
    private final String produtoNome;
    private final double quantidade;
    private final double precoUnitario;
    private final double subtotal;

    public ItemVenda(int id, int vendaId, int produtoId, String produtoNome,
                     double quantidade, double precoUnitario, double subtotal) {
        this.id = id; this.vendaId = vendaId; this.produtoId = produtoId;
        this.produtoNome = produtoNome; this.quantidade = quantidade;
        this.precoUnitario = precoUnitario; this.subtotal = subtotal;
    }

    public int    getId()             { return id; }
    public int    getVendaId()        { return vendaId; }
    public int    getProdutoId()      { return produtoId; }
    public String getProdutoNome()    { return produtoNome; }
    public double getQuantidade()     { return quantidade; }
    public double getPrecoUnitario()  { return precoUnitario; }
    public double getSubtotal()       { return subtotal; }
}
