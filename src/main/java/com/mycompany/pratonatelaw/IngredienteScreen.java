package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.*;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class IngredienteScreen extends JFrame {
    private JTextField nomeField, descontoField, descricaoField, precoField, notaField;
    private JComboBox<String> gostoCombo;
    private boolean modoEdicao = false;
    private int idEdicao;
    private String nomeOriginal;
    
    private IngredienteRepository ingredienteRepo;
    private GostoRepository gostoRepo;
    
    public IngredienteScreen() {
        this.ingredienteRepo = new IngredienteRepository();
        this.gostoRepo = new GostoRepository();
        
        initializeUI();
        setTitle("Cadastro de Ingrediente");
        this.modoEdicao = false;
        carregarGostos();
    }
    
    public IngredienteScreen(String nomeIngrediente) {
        this.ingredienteRepo = new IngredienteRepository();
        this.gostoRepo = new GostoRepository();
        
        initializeUI();
        setTitle("Editar Ingrediente");
        this.modoEdicao = true;
        this.nomeOriginal = nomeIngrediente;
        carregarGostos();
        carregarDados(nomeIngrediente);
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 550);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titulo = new JLabel(modoEdicao ? "Editar Ingrediente" : "Cadastro de Ingrediente");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.BLACK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        
        nomeField = new JTextField();
        descontoField = new JTextField();
        descricaoField = new JTextField();
        precoField = new JTextField();
        notaField = new JTextField();
        gostoCombo = new JComboBox<>();
        
        formPanel.add(criarCampoComLabel("Nome:*", nomeField));
        formPanel.add(Box.createVerticalStrut(10));
        
        JPanel gostoPanel = new JPanel(new BorderLayout());
        JLabel gostoLabel = new JLabel("Gosto:*");
        gostoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gostoLabel.setForeground(Color.BLACK);
        gostoCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        gostoCombo.setForeground(Color.BLACK);
        gostoPanel.add(gostoLabel, BorderLayout.NORTH);
        gostoPanel.add(gostoCombo, BorderLayout.CENTER);
        gostoPanel.setMaximumSize(new Dimension(350, 50));
        formPanel.add(gostoPanel);
        formPanel.add(Box.createVerticalStrut(10));
        
        formPanel.add(criarCampoComLabel("Desconto (%):", descontoField));
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(criarCampoComLabel("Descricao (opcional):", descricaoField));
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(criarCampoComLabel("Preco Medio (R$):*", precoField));
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(criarCampoComLabel("Nota (1-5, opcional):", notaField));
        
        JButton salvarBtn = new JButton(modoEdicao ? "Atualizar" : "Salvar");
        salvarBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        salvarBtn.setPreferredSize(new Dimension(150, 40));
        salvarBtn.setFont(new Font("Arial", Font.BOLD, 12));
        salvarBtn.setBackground(new Color(70, 130, 180));
        salvarBtn.setForeground(Color.BLACK);
        salvarBtn.setFocusPainted(false);
        salvarBtn.addActionListener(e -> salvarIngrediente());
        
        mainPanel.add(titulo);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(salvarBtn);
        
        add(mainPanel);
    }
    
    private JPanel criarCampoComLabel(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        jLabel.setForeground(Color.BLACK);
        field.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.BLACK));
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        field.setForeground(Color.BLACK);
        panel.add(jLabel, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(350, 50));
        return panel;
    }
    
    private void carregarGostos() {
        try {
            gostoCombo.removeAllItems();
            gostoCombo.addItem("Selecione...");
            
            List<String> gostos = gostoRepo.listarNomes();
            for (String gosto : gostos) {
                gostoCombo.addItem(gosto);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar gostos: " + e.getMessage());
        }
    }
    
    private void carregarDados(String nomeIngrediente) {
        try {
            Ingrediente ingrediente = ingredienteRepo.buscarPorNome(nomeIngrediente);
            if (ingrediente != null) {
                this.idEdicao = ingrediente.getId();
                nomeField.setText(ingrediente.getNome());
                
                if (ingrediente.getGosto() != null) {
                    gostoCombo.setSelectedItem(ingrediente.getGosto());
                }
                
                descontoField.setText(String.valueOf(ingrediente.getDesconto()));
                descricaoField.setText(ingrediente.getDescricao() != null ? ingrediente.getDescricao() : "");
                precoField.setText(String.valueOf(ingrediente.getPrecoMedio()));
                notaField.setText(ingrediente.getNota() != null && ingrediente.getNota() > 0 ? String.valueOf(ingrediente.getNota()) : "");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + e.getMessage());
        }
    }
    
    private void salvarIngrediente() {
        try {
            String nome = nomeField.getText().trim();
            String gosto = (String) gostoCombo.getSelectedItem();
            
            ValidacaoService.validarNome(nome);
            
            if ("Selecione...".equals(gosto)) {
                throw new IllegalArgumentException("Selecione um gosto!");
            }
            
            double desconto = 0.0;
            if (!descontoField.getText().trim().isEmpty()) {
                try {
                    desconto = Double.parseDouble(descontoField.getText().trim());
                    if (desconto < 0 || desconto > 100) {
                        throw new IllegalArgumentException("Desconto deve ser entre 0 e 100%!");
                    }
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Desconto deve ser um numero valido!");
                }
            }
            
            String descricao = descricaoField.getText().trim();
            double precoMedio = ValidacaoService.validarPreco(precoField.getText(), true);
            Double nota = ValidacaoService.validarNota(notaField.getText());
            
            if (modoEdicao) {
                Ingrediente ingrediente = new Ingrediente(idEdicao, nome, gosto, desconto, descricao, precoMedio, nota);
                ingredienteRepo.atualizar(ingrediente);
                JOptionPane.showMessageDialog(this, "Ingrediente atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                Ingrediente ingrediente = new Ingrediente(0, nome, gosto, desconto, descricao, precoMedio, nota);
                ingredienteRepo.salvar(ingrediente);
                JOptionPane.showMessageDialog(this, "Ingrediente salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
            
            dispose();
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar ingrediente: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}