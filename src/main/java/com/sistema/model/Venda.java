package com.sistema.model;

public class Venda {
    private final int    id;
    private final String data;
    private final String operador;
    private final int    clienteId;
    private final String clienteNome;
    private final double subtotal;
    private final double desconto;
    private final double total;
    private final String pagamento;
    private final String status;
    private final String observacao;

    public Venda(int id, String data, String operador, int clienteId, String clienteNome,
                 double subtotal, double desconto, double total, String pagamento,
                 String status, String observacao) {
        this.id = id; this.data = data; this.operador = operador;
        this.clienteId = clienteId; this.clienteNome = clienteNome;
        this.subtotal = subtotal; this.desconto = desconto; this.total = total;
        this.pagamento = pagamento; this.status = status;
        this.observacao = observacao == null ? "" : observacao;
    }

    public int    getId()           { return id; }
    public String getData()         { return data; }
    public String getOperador()     { return operador; }
    public int    getClienteId()    { return clienteId; }
    public String getClienteNome()  { return clienteNome; }
    public double getSubtotal()     { return subtotal; }
    public double getDesconto()     { return desconto; }
    public double getTotal()        { return total; }
    public String getPagamento()    { return pagamento; }
    public String getStatus()       { return status; }
    public String getObservacao()   { return observacao; }
}
