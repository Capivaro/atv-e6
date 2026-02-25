package com.mycompany.pratonatelaw;

public class Ingrediente extends BaseEntity {
    private String gosto;
    private double desconto;
    private String descricao;
    private double precoMedio;
    
    public Ingrediente() {
        super();
    }
    
    public Ingrediente(int id, String nome, String gosto, double desconto, 
                       String descricao, double precoMedio, Double nota) {
        super(id, nome, nota);
        this.gosto = gosto;
        this.desconto = desconto;
        this.descricao = descricao;
        this.precoMedio = precoMedio;
    }
    
    public String getGosto() { return gosto; }
    public void setGosto(String gosto) { this.gosto = gosto; }
    
    public double getDesconto() { return desconto; }
    public void setDesconto(double desconto) { this.desconto = desconto; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public double getPrecoMedio() { return precoMedio; }
    public void setPrecoMedio(double precoMedio) { this.precoMedio = precoMedio; }
}