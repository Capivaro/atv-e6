package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.*;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class GostoScreen extends JFrame {
    private JTextField nomeField, especificacoesField, notaField;
    private boolean modoEdicao = false;
    private int idEdicao;
    private String nomeOriginal;
    
    private GostoRepository gostoRepo;
    
    public GostoScreen() {
        this.gostoRepo = new GostoRepository();
        initializeUI();
        setTitle("Cadastro de Gosto");
        this.modoEdicao = false;
    }
    
    public GostoScreen(String nomeGosto) {
        this.gostoRepo = new GostoRepository();
        initializeUI();
        setTitle("Editar Gosto");
        this.modoEdicao = true;
        this.nomeOriginal = nomeGosto;
        carregarDados(nomeGosto);
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titulo = new JLabel(modoEdicao ? "Editar Gosto" : "Cadastro de Gosto");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.BLACK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        
        nomeField = new JTextField();
        especificacoesField = new JTextField();
        notaField = new JTextField();
        
        formPanel.add(criarCampoComLabel("Nome:*", nomeField));
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(criarCampoComLabel("Especificacoes (opcional):", especificacoesField));
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(criarCampoComLabel("Nota (1-5, opcional):", notaField));
        
        JButton salvarBtn = new JButton(modoEdicao ? "Atualizar" : "Salvar");
        salvarBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        salvarBtn.setPreferredSize(new Dimension(150, 40));
        salvarBtn.setFont(new Font("Arial", Font.BOLD, 12));
        salvarBtn.setBackground(new Color(70, 130, 180));
        salvarBtn.setForeground(Color.BLACK);
        salvarBtn.setFocusPainted(false);
        salvarBtn.addActionListener(e -> salvarGosto());
        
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
    
    private void carregarDados(String nomeGosto) {
        try {
            Gosto gosto = gostoRepo.buscarPorNome(nomeGosto);
            if (gosto != null) {
                this.idEdicao = gosto.getId();
                nomeField.setText(gosto.getNome());
                especificacoesField.setText(gosto.getEspecificacoes() != null ? gosto.getEspecificacoes() : "");
                notaField.setText(gosto.getNota() != null && gosto.getNota() > 0 ? String.valueOf(gosto.getNota()) : "");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + e.getMessage());
        }
    }
    
    private void salvarGosto() {
        try {
            String nome = nomeField.getText().trim();
            String especificacoes = especificacoesField.getText().trim();
            
            ValidacaoService.validarNome(nome);
            Double nota = ValidacaoService.validarNota(notaField.getText());
            
            if (modoEdicao) {
                Gosto gosto = new Gosto(idEdicao, nome, especificacoes, nota);
                gostoRepo.atualizar(gosto);
                JOptionPane.showMessageDialog(this, "Gosto atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                Gosto gosto = new Gosto(0, nome, especificacoes, nota);
                gostoRepo.salvar(gosto);
                JOptionPane.showMessageDialog(this, "Gosto salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
            
            dispose();
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar gosto: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}