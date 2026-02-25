package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.*;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class TipoScreen extends JFrame {
    private JTextField nomeField, notaField;
    private JTextArea descricaoArea;
    private boolean modoEdicao = false;
    private int idEdicao;
    private String nomeOriginal;
    
    private TipoRepository tipoRepo;
    
    public TipoScreen() {
        this.tipoRepo = new TipoRepository();
        initializeUI();
        setTitle("Cadastro de Tipo");
        this.modoEdicao = false;
    }
    
    public TipoScreen(String nomeTipo) {
        this.tipoRepo = new TipoRepository();
        initializeUI();
        setTitle("Editar Tipo");
        this.modoEdicao = true;
        this.nomeOriginal = nomeTipo;
        carregarDados(nomeTipo);
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titulo = new JLabel(modoEdicao ? "EDITAR TIPO" : "CADASTRO TIPO");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(Color.BLACK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        
        nomeField = new JTextField();
        notaField = new JTextField();
        descricaoArea = new JTextArea(4, 30);
        
        formPanel.add(criarCampoComLabel("Nome do Tipo:*", nomeField));
        formPanel.add(Box.createVerticalStrut(20));
        
        JPanel descPanel = new JPanel(new BorderLayout());
        JLabel descLabel = new JLabel("Descricao:");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(Color.BLACK);
        descricaoArea.setLineWrap(true);
        descricaoArea.setWrapStyleWord(true);
        descricaoArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        descricaoArea.setFont(new Font("Arial", Font.PLAIN, 12));
        descricaoArea.setForeground(Color.BLACK);
        
        descPanel.add(descLabel, BorderLayout.NORTH);
        descPanel.add(new JScrollPane(descricaoArea), BorderLayout.CENTER);
        descPanel.setMaximumSize(new Dimension(400, 120));
        formPanel.add(descPanel);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(criarCampoComLabel("Nota (1-5, opcional):", notaField));
        
        JButton salvarBtn = new JButton(modoEdicao ? "Atualizar Tipo" : "Salvar Tipo");
        salvarBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        salvarBtn.setPreferredSize(new Dimension(150, 40));
        salvarBtn.setFont(new Font("Arial", Font.BOLD, 14));
        salvarBtn.setBackground(new Color(70, 130, 180));
        salvarBtn.setForeground(Color.BLACK);
        salvarBtn.setFocusPainted(false);
        salvarBtn.addActionListener(e -> salvarTipo());
        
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
    
    private void carregarDados(String nomeTipo) {
        try {
            Tipo tipo = tipoRepo.buscarPorNome(nomeTipo);
            if (tipo != null) {
                this.idEdicao = tipo.getId();
                nomeField.setText(tipo.getNome());
                descricaoArea.setText(tipo.getDescricao() != null ? tipo.getDescricao() : "");
                notaField.setText(tipo.getNota() != null && tipo.getNota() > 0 ? String.valueOf(tipo.getNota()) : "");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + e.getMessage());
        }
    }
    
    private void salvarTipo() {
        try {
            String nome = nomeField.getText().trim();
            String descricao = descricaoArea.getText().trim();
            
            ValidacaoService.validarNome(nome);
            Double nota = ValidacaoService.validarNota(notaField.getText());
            
            if (modoEdicao) {
                Tipo tipo = new Tipo(idEdicao, nome, descricao, nota);
                tipoRepo.atualizar(tipo);
                JOptionPane.showMessageDialog(this, "Tipo atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                Tipo tipo = new Tipo(0, nome, descricao, nota);
                tipoRepo.salvar(tipo);
                JOptionPane.showMessageDialog(this, "Tipo salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
            
            dispose();
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar tipo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}