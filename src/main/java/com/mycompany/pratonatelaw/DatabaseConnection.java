package com.mycompany.pratonatelaw;

import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/prato_na_tela";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL não encontrado", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    public static void inicializarBanco() {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/", USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE DATABASE IF NOT EXISTS prato_na_tela");
            stmt.execute("USE prato_na_tela");
            
            criarTabelas(stmt);
            System.out.println("Banco de dados inicializado com sucesso!");
            
        } catch (SQLException e) {
            System.err.println("❌ Erro ao inicializar banco: " + e.getMessage());
            throw new RuntimeException("Falha na inicialização do banco", e);
        }
    }
    
    private static void criarTabelas(Statement stmt) throws SQLException {
        // Tabelas existentes
        stmt.execute("CREATE TABLE IF NOT EXISTS gostos (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "nome VARCHAR(100) NOT NULL UNIQUE, " +
            "especificacoes TEXT, " +
            "nota DECIMAL(3,1), " +
            "ativo BOOLEAN DEFAULT TRUE)");
        
        stmt.execute("CREATE TABLE IF NOT EXISTS tipos (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "nome VARCHAR(100) NOT NULL UNIQUE, " +
            "descricao TEXT, " +
            "nota DECIMAL(3,1), " +
            "ativo BOOLEAN DEFAULT TRUE)");
        
        stmt.execute("CREATE TABLE IF NOT EXISTS ingredientes (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "nome VARCHAR(100) NOT NULL UNIQUE, " +
            "gosto_id INT, " +
            "desconto DECIMAL(5,2) DEFAULT 0, " +
            "descricao TEXT, " +
            "preco_medio DECIMAL(10,2) DEFAULT 0, " +
            "nota DECIMAL(3,1), " +
            "ativo BOOLEAN DEFAULT TRUE, " +
            "FOREIGN KEY (gosto_id) REFERENCES gostos(id))");
        
        stmt.execute("CREATE TABLE IF NOT EXISTS receitas (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "nome VARCHAR(100) NOT NULL UNIQUE, " +
            "tipo_id INT, " +
            "gosto_id INT, " +
            "descricao TEXT, " +
            "preco_medio DECIMAL(10,2) DEFAULT 0, " +
            "nota DECIMAL(3,1), " +
            "ativo BOOLEAN DEFAULT TRUE, " +
            "FOREIGN KEY (tipo_id) REFERENCES tipos(id), " +
            "FOREIGN KEY (gosto_id) REFERENCES gostos(id))");
        
        stmt.execute("CREATE TABLE IF NOT EXISTS receita_ingredientes (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "receita_id INT, " +
            "ingrediente_id INT, " +
            "quantidade VARCHAR(50), " +
            "observacoes TEXT, " +
            "FOREIGN KEY (receita_id) REFERENCES receitas(id) ON DELETE CASCADE, " +
            "FOREIGN KEY (ingrediente_id) REFERENCES ingredientes(id), " +
            "UNIQUE(receita_id, ingrediente_id))");
        
        // NOVA TABELA: configuracoes (para salvar saldo)
        stmt.execute("CREATE TABLE IF NOT EXISTS configuracoes (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "chave VARCHAR(50) UNIQUE, " +
            "valor VARCHAR(255))");
        
        System.out.println("Tabelas criadas/verificadas!");
    }
}