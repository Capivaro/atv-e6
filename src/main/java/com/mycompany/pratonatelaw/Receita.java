package com.mycompany.pratonatelaw;

import java.util.ArrayList;
import java.util.List;

public class Receita extends BaseEntity {
    private String tipo;
    private String gosto;
    private String descricao;
    private double precoMedio;
    private boolean selecionada; 
    private List<IngredienteReceita> ingredientes;
    
    public Receita() {
        super();
        this.selecionada = false;
        this.ingredientes = new ArrayList<>();
    }
    
    public Receita(int id, String nome, String tipo, String gosto, 
                   String descricao, double precoMedio, Double nota) {
        super(id, nome, nota);
        this.tipo = tipo;
        this.gosto = gosto;
        this.descricao = descricao;
        this.precoMedio = precoMedio;
        this.selecionada = false;
        this.ingredientes = new ArrayList<>();
    }
    
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
    public String getGosto() { return gosto; }
    public void setGosto(String gosto) { this.gosto = gosto; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public double getPrecoMedio() { return precoMedio; }
    public void setPrecoMedio(double precoMedio) { this.precoMedio = precoMedio; }
    
    public boolean isSelecionada() { return selecionada; }
    public void setSelecionada(boolean selecionada) { this.selecionada = selecionada; }
    
    public List<IngredienteReceita> getIngredientes() { return ingredientes; }
    public void setIngredientes(List<IngredienteReceita> ingredientes) { 
        this.ingredientes = ingredientes; 
    }
    public void addIngrediente(IngredienteReceita ingrediente) { 
        this.ingredientes.add(ingrediente); 
    }
    
    @Override
    public String toString() {
        return nome + " - R$ " + String.format("%.2f", precoMedio);
    }
}