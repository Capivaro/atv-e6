package com.mycompany.pratonatelaw;

public class Tipo extends BaseEntity {
    private String descricao;
    
    public Tipo() {
        super();
    }
    
    public Tipo(int id, String nome, String descricao, Double nota) {
        super(id, nome, nota);
        this.descricao = descricao;
    }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}