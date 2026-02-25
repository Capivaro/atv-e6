package com.mycompany.pratonatelaw;

public class Gosto extends BaseEntity {
    private String especificacoes;
    
    public Gosto() {
        super();
    }
    
    public Gosto(int id, String nome, String especificacoes, Double nota) {
        super(id, nome, nota);
        this.especificacoes = especificacoes;
    }
    
    public String getEspecificacoes() { return especificacoes; }
    public void setEspecificacoes(String especificacoes) { this.especificacoes = especificacoes; }
}