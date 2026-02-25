package com.mycompany.pratonatelaw;

public class ValidacaoService {
    
    public static void validarNome(String nome) throws IllegalArgumentException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório!");
        }
    }
    
    public static Double validarNota(String notaStr) throws IllegalArgumentException {
        if (notaStr == null || notaStr.trim().isEmpty()) {
            return null;
        }
        try {
            double nota = Double.parseDouble(notaStr.trim());
            if (nota < 1 || nota > 5) {
                throw new IllegalArgumentException("Nota deve ser entre 1 e 5!");
            }
            return nota;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nota deve ser um número válido!");
        }
    }
    
    public static double validarPreco(String precoStr, boolean obrigatorio) throws IllegalArgumentException {
        if (precoStr == null || precoStr.trim().isEmpty()) {
            if (obrigatorio) {
                throw new IllegalArgumentException("Preço médio é obrigatório!");
            }
            return 0.0;
        }
        try {
            double preco = Double.parseDouble(precoStr.trim());
            if (preco < 0) {
                throw new IllegalArgumentException("Preço deve ser maior que zero!");
            }
            return preco;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Preço deve ser um número válido!");
        }
    }
}