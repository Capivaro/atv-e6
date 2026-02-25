package com.mycompany.pratonatelaw;

public class IngredienteReceita {
    private int id;
    private String nome;
    private String quantidade;
    private String observacoes;
    
    public IngredienteReceita() {}
    
    public IngredienteReceita(int id, String nome, String quantidade, String observacoes) {
        this.id = id;
        this.nome = nome;
        this.quantidade = quantidade;
        this.observacoes = observacoes;
    }
    
    public IngredienteReceita(String nome, String quantidade, String observacoes) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.observacoes = observacoes;
    }
    
    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getQuantidade() { return quantidade; }
    public void setQuantidade(String quantidade) { this.quantidade = quantidade; }
    
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    
    @Override
    public String toString() {
        return nome + " - " + quantidade;
    }
}