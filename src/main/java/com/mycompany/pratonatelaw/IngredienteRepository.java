package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.Ingrediente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredienteRepository extends BaseRepository<Ingrediente> {
    
    @Override
    protected String getTableName() {
        return "ingredientes";
    }
    
    @Override
    protected Ingrediente mapResultSetToEntity(ResultSet rs) throws SQLException {
        return new Ingrediente(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("gosto_nome"),
            rs.getDouble("desconto"),
            rs.getString("descricao"),
            rs.getDouble("preco_medio"),
            rs.getDouble("nota")
        );
    }
    
    public void salvar(Ingrediente ingrediente) throws SQLException {
        String sql = "INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) " +
                    "VALUES (?, (SELECT id FROM gostos WHERE nome = ?), ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ingrediente.getNome());
            stmt.setString(2, ingrediente.getGosto());
            stmt.setDouble(3, ingrediente.getDesconto());
            stmt.setString(4, ingrediente.getDescricao());
            stmt.setDouble(5, ingrediente.getPrecoMedio());
            stmt.setObject(6, ingrediente.getNota(), Types.DECIMAL);
            stmt.executeUpdate();
        }
    }
    
    public void atualizar(Ingrediente ingrediente) throws SQLException {
        String sql = "UPDATE ingredientes SET nome = ?, gosto_id = (SELECT id FROM gostos WHERE nome = ?), " +
                    "desconto = ?, descricao = ?, preco_medio = ?, nota = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ingrediente.getNome());
            stmt.setString(2, ingrediente.getGosto());
            stmt.setDouble(3, ingrediente.getDesconto());
            stmt.setString(4, ingrediente.getDescricao());
            stmt.setDouble(5, ingrediente.getPrecoMedio());
            stmt.setObject(6, ingrediente.getNota(), Types.DECIMAL);
            stmt.setInt(7, ingrediente.getId());
            stmt.executeUpdate();
        }
    }
    
    public Ingrediente buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT i.*, g.nome as gosto_nome FROM ingredientes i " +
                    "LEFT JOIN gostos g ON i.gosto_id = g.id " +
                    "WHERE i.nome = ? AND i.ativo = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToEntity(rs);
            }
        }
        return null;
    }
    
    public boolean isEmUso(String nomeIngrediente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM receita_ingredientes ri " +
                    "JOIN ingredientes i ON ri.ingrediente_id = i.id " +
                    "WHERE i.nome = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeIngrediente);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}