package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.Gosto;
import java.sql.*;

public class GostoRepository extends BaseRepository<Gosto> {
    
    @Override
    protected String getTableName() {
        return "gostos";
    }
    
    @Override
    protected Gosto mapResultSetToEntity(ResultSet rs) throws SQLException {
        return new Gosto(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("especificacoes"),
            rs.getDouble("nota")
        );
    }
    
    public void salvar(Gosto gosto) throws SQLException {
        String sql = "INSERT INTO gostos (nome, especificacoes, nota) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, gosto.getNome());
            stmt.setString(2, gosto.getEspecificacoes());
            stmt.setObject(3, gosto.getNota(), Types.DECIMAL);
            stmt.executeUpdate();
        }
    }
    
    public void atualizar(Gosto gosto) throws SQLException {
        String sql = "UPDATE gostos SET nome = ?, especificacoes = ?, nota = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, gosto.getNome());
            stmt.setString(2, gosto.getEspecificacoes());
            stmt.setObject(3, gosto.getNota(), Types.DECIMAL);
            stmt.setInt(4, gosto.getId());
            stmt.executeUpdate();
        }
    }
    
    public Gosto buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT * FROM gostos WHERE nome = ? AND ativo = TRUE";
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
    
    public boolean isEmUso(String nomeGosto) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ingredientes WHERE gosto_id = " +
                    "(SELECT id FROM gostos WHERE nome = ?) AND ativo = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nomeGosto);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}