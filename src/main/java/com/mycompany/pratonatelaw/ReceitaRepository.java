package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.Receita;
import com.mycompany.pratonatelaw.IngredienteReceita;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReceitaRepository extends BaseRepository<Receita> {
    
    @Override
    protected String getTableName() {
        return "receitas";
    }
    
    @Override
    protected Receita mapResultSetToEntity(ResultSet rs) throws SQLException {
        return new Receita(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("tipo_nome"),
            rs.getString("gosto_nome"),
            rs.getString("descricao"),
            rs.getDouble("preco_medio"),
            rs.getDouble("nota")
        );
    }
    
    public void salvar(Receita receita) throws SQLException {
        String sql = "INSERT INTO receitas (nome, tipo_id, gosto_id, descricao, preco_medio, nota) " +
                    "VALUES (?, (SELECT id FROM tipos WHERE nome = ?), " +
                    "(SELECT id FROM gostos WHERE nome = ?), ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, receita.getNome());
            stmt.setString(2, receita.getTipo());
            stmt.setString(3, receita.getGosto());
            stmt.setString(4, receita.getDescricao());
            stmt.setDouble(5, receita.getPrecoMedio());
            stmt.setObject(6, receita.getNota(), Types.DECIMAL);
            stmt.executeUpdate();
            
            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                receita.setId(generatedKeys.getInt(1));
            }
        }
    }
    
    public void atualizar(Receita receita) throws SQLException {
        String sql = "UPDATE receitas SET nome = ?, tipo_id = (SELECT id FROM tipos WHERE nome = ?), " +
                    "gosto_id = (SELECT id FROM gostos WHERE nome = ?), descricao = ?, " +
                    "preco_medio = ?, nota = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, receita.getNome());
            stmt.setString(2, receita.getTipo());
            stmt.setString(3, receita.getGosto());
            stmt.setString(4, receita.getDescricao());
            stmt.setDouble(5, receita.getPrecoMedio());
            stmt.setObject(6, receita.getNota(), Types.DECIMAL);
            stmt.setInt(7, receita.getId());
            stmt.executeUpdate();
        }
    }
    
    public Receita buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT r.*, t.nome as tipo_nome, g.nome as gosto_nome " +
                    "FROM receitas r " +
                    "LEFT JOIN tipos t ON r.tipo_id = t.id " +
                    "LEFT JOIN gostos g ON r.gosto_id = g.id " +
                    "WHERE r.nome = ? AND r.ativo = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Receita receita = mapResultSetToEntity(rs);
                List<IngredienteReceita> ingredientes = getIngredientesReceita(receita.getId());
                receita.setIngredientes(ingredientes);
                return receita;
            }
        }
        return null;
    }
    
    public List<Receita> buscarComFiltros(String filtroTipo, String filtroGosto, 
                                          Double notaMinima, Double precoMaximo) throws SQLException {
        List<Receita> receitas = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, t.nome as tipo_nome, g.nome as gosto_nome " +
            "FROM receitas r " +
            "LEFT JOIN tipos t ON r.tipo_id = t.id " +
            "LEFT JOIN gostos g ON r.gosto_id = g.id " +
            "WHERE r.ativo = TRUE"
        );
        
        List<Object> params = new ArrayList<>();
        
        if (filtroTipo != null && !filtroTipo.isEmpty()) {
            sql.append(" AND t.nome = ?");
            params.add(filtroTipo);
        }
        
        if (filtroGosto != null && !filtroGosto.isEmpty()) {
            sql.append(" AND g.nome = ?");
            params.add(filtroGosto);
        }
        
        if (notaMinima != null) {
            sql.append(" AND r.nota >= ?");
            params.add(notaMinima);
        }
        
        if (precoMaximo != null) {
            sql.append(" AND r.preco_medio <= ?");
            params.add(precoMaximo);
        }
        
        sql.append(" ORDER BY r.nome");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Receita receita = mapResultSetToEntity(rs);
                List<IngredienteReceita> ingredientes = getIngredientesReceita(receita.getId());
                receita.setIngredientes(ingredientes);
                receitas.add(receita);
            }
        }
        return receitas;
    }
    
    public void adicionarIngrediente(int receitaId, String nomeIngrediente, 
                                     String quantidade, String observacoes) throws SQLException {
        String sql = "INSERT INTO receita_ingredientes (receita_id, ingrediente_id, quantidade, observacoes) " +
                    "VALUES (?, (SELECT id FROM ingredientes WHERE nome = ?), ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, receitaId);
            stmt.setString(2, nomeIngrediente);
            stmt.setString(3, quantidade);
            stmt.setString(4, observacoes);
            stmt.executeUpdate();
        }
    }
    
    public void limparIngredientes(int receitaId) throws SQLException {
        String sql = "DELETE FROM receita_ingredientes WHERE receita_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, receitaId);
            stmt.executeUpdate();
        }
    }
    
    public List<IngredienteReceita> getIngredientesReceita(int receitaId) throws SQLException {
        List<IngredienteReceita> ingredientes = new ArrayList<>();
        String sql = "SELECT ri.id, i.nome, ri.quantidade, ri.observacoes " +
                    "FROM receita_ingredientes ri " +
                    "JOIN ingredientes i ON ri.ingrediente_id = i.id " +
                    "WHERE ri.receita_id = ? AND i.ativo = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, receitaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ingredientes.add(new IngredienteReceita(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("quantidade"),
                    rs.getString("observacoes")
                ));
            }
        }
        return ingredientes;
    }
}