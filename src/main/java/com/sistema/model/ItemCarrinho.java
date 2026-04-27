package com.sistema.model;

public class ItemCarrinho {
    public int    produtoId;
    public String nome;
    public double precoUnit;
    public double quantidade;
    public double estoqueDisp;

    public ItemCarrinho(int produtoId, String nome, double precoUnit,
                        double quantidade, double estoqueDisp) {
        this.produtoId   = produtoId;
        this.nome        = nome;
        this.precoUnit   = precoUnit;
        this.quantidade  = quantidade;
        this.estoqueDisp = estoqueDisp;
    }

    public double getSubtotal() { return precoUnit * quantidade; }
}
