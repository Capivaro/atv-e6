package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.Tipo;
import java.sql.*;

public class TipoRepository extends BaseRepository<Tipo> {
    
    @Override
    protected String getTableName() {
        return "tipos";
    }
    
    @Override
    protected Tipo mapResultSetToEntity(ResultSet rs) throws SQLException {
        return new Tipo(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getDouble("nota")
        );
    }
    
    public void salvar(Tipo tipo) throws SQLException {
        String sql = "INSERT INTO tipos (nome, descricao, nota) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tipo.getNome());
            stmt.setString(2, tipo.getDescricao());
            stmt.setObject(3, tipo.getNota(), Types.DECIMAL);
            stmt.executeUpdate();
        }
    }
    
    public void atualizar(Tipo tipo) throws SQLException {
        String sql = "UPDATE tipos SET nome = ?, descricao = ?, nota = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tipo.getNome());
            stmt.setString(2, tipo.getDescricao());
            stmt.setObject(3, tipo.getNota(), Types.DECIMAL);
            stmt.setInt(4, tipo.getId());
            stmt.executeUpdate();
        }
    }
    
    public Tipo buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT * FROM tipos WHERE nome = ? AND ativo = TRUE";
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
    
    public boolean isEmUso(String nomeTipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM receitas WHERE tipo_id = " +
                    "(SELECT id FROM tipos WHERE nome = ?) AND ativo = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeTipo);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}