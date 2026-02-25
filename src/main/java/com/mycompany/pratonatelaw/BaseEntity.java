package com.mycompany.pratonatelaw;

public abstract class BaseEntity {
    protected int id;
    protected String nome;
    protected Double nota;
    protected boolean ativo;
    
    public BaseEntity() {
        this.ativo = true;
    }
    
    public BaseEntity(int id, String nome, Double nota) {
        this.id = id;
        this.nome = nome;
        this.nota = nota;
        this.ativo = true;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }
    
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}