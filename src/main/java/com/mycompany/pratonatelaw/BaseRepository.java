package com.mycompany.pratonatelaw;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseRepository<T> {
    protected abstract String getTableName();
    protected abstract T mapResultSetToEntity(ResultSet rs) throws SQLException;
    
    public List<String> listarNomes() throws SQLException {
        List<String> nomes = new ArrayList<>();
        String sql = "SELECT nome FROM " + getTableName() + " WHERE ativo = TRUE ORDER BY nome";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                nomes.add(rs.getString("nome"));
            }
        }
        return nomes;
    }
    
    public boolean existePorNome(String nome) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + getTableName() + " WHERE nome = ? AND ativo = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
    
    public boolean excluirLogico(String nome) throws SQLException {
        String sql = "UPDATE " + getTableName() + " SET ativo = FALSE WHERE nome = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            return stmt.executeUpdate() > 0;
        }
    }
}