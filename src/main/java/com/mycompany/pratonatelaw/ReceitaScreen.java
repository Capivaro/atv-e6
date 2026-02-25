package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.*;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReceitaScreen extends JFrame {
    private JTextField nomeField, descricaoField, precoField, notaField;
    private JComboBox<String> tipoCombo, gostoCombo, ingredienteCombo;
    private JTextField quantidadeField, observacoesField;
    private JList<IngredienteReceita> ingredientesList;
    private DefaultListModel<IngredienteReceita> ingredientesListModel;
    private boolean modoEdicao = false;
    private int idEdicao;
    private String nomeOriginal;
    
    private ReceitaRepository receitaRepo;
    private TipoRepository tipoRepo;
    private GostoRepository gostoRepo;
    private IngredienteRepository ingredienteRepo;
    
    public ReceitaScreen() {
        this.receitaRepo = new ReceitaRepository();
        this.tipoRepo = new TipoRepository();
        this.gostoRepo = new GostoRepository();
        this.ingredienteRepo = new IngredienteRepository();
        
        initializeUI();
        setTitle("Cadastro de Receita");
        this.modoEdicao = false;
        carregarCombos();
    }
    
    public ReceitaScreen(String nomeReceita) {
        this.receitaRepo = new ReceitaRepository();
        this.tipoRepo = new TipoRepository();
        this.gostoRepo = new GostoRepository();
        this.ingredienteRepo = new IngredienteRepository();
        
        initializeUI();
        setTitle("Editar Receita");
        this.modoEdicao = true;
        this.nomeOriginal = nomeReceita;
        carregarCombos();
        carregarDados(nomeReceita);
    }
    
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 700);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titulo = new JLabel(modoEdicao ? "Editar Receita" : "Cadastro de Receita");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.BLACK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        
        nomeField = new JTextField();
        descricaoField = new JTextField();
        precoField = new JTextField();
        notaField = new JTextField();
        tipoCombo = new JComboBox<>();
        gostoCombo = new JComboBox<>();
        
        formPanel.add(criarCampoComLabel("Nome:*", nomeField));
        formPanel.add(Box.createVerticalStrut(10));
        
        JPanel tipoPanel = new JPanel(new BorderLayout());
        JLabel tipoLabel = new JLabel("Tipo:*");
        tipoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        tipoLabel.setForeground(Color.BLACK);
        tipoCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        tipoCombo.setForeground(Color.BLACK);
        tipoPanel.add(tipoLabel, BorderLayout.NORTH);
        tipoPanel.add(tipoCombo, BorderLayout.CENTER);
        tipoPanel.setMaximumSize(new Dimension(400, 50));
        formPanel.add(tipoPanel);
        formPanel.add(Box.createVerticalStrut(10));
        
        JPanel gostoPanel = new JPanel(new BorderLayout());
        JLabel gostoLabel = new JLabel("Gosto:*");
        gostoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gostoLabel.setForeground(Color.BLACK);
        gostoCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        gostoCombo.setForeground(Color.BLACK);
        gostoPanel.add(gostoLabel, BorderLayout.NORTH);
        gostoPanel.add(gostoCombo, BorderLayout.CENTER);
        gostoPanel.setMaximumSize(new Dimension(400, 50));
        formPanel.add(gostoPanel);
        formPanel.add(Box.createVerticalStrut(10));
        
        formPanel.add(criarCampoComLabel("Descricao (opcional):", descricaoField));
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(criarCampoComLabel("Preco Medio (R$):*", precoField));
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(criarCampoComLabel("Nota (1-5, opcional):", notaField));
        formPanel.add(Box.createVerticalStrut(20));
        
        JLabel ingredientesLabel = new JLabel("Ingredientes:");
        ingredientesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        ingredientesLabel.setForeground(Color.BLACK);
        ingredientesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(ingredientesLabel);
        formPanel.add(Box.createVerticalStrut(10));
        
        JPanel addIngredientePanel = new JPanel();
        addIngredientePanel.setLayout(new BoxLayout(addIngredientePanel, BoxLayout.Y_AXIS));
        addIngredientePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel ingredienteComboPanel = new JPanel(new BorderLayout());
        JLabel ingredienteLabel = new JLabel("Ingrediente:");
        ingredienteLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        ingredienteLabel.setForeground(Color.BLACK);
        ingredienteCombo = new JComboBox<>();
        ingredienteCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        ingredienteCombo.setForeground(Color.BLACK);
        ingredienteComboPanel.add(ingredienteLabel, BorderLayout.NORTH);
        ingredienteComboPanel.add(ingredienteCombo, BorderLayout.CENTER);
        ingredienteComboPanel.setMaximumSize(new Dimension(400, 50));
        
        JPanel detalhesPanel = new JPanel();
        detalhesPanel.setLayout(new GridLayout(1, 2, 10, 0));
        
        quantidadeField = new JTextField();
        observacoesField = new JTextField();
        
        detalhesPanel.add(criarCampoComLabelPequeno("Quantidade:", quantidadeField));
        detalhesPanel.add(criarCampoComLabelPequeno("Observacoes:", observacoesField));
        detalhesPanel.setMaximumSize(new Dimension(400, 50));
        
        JPanel botoesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton adicionarIngredienteBtn = new JButton("Adicionar Ingrediente");
        JButton removerIngredienteBtn = new JButton("Remover Selecionado");
        
        adicionarIngredienteBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        adicionarIngredienteBtn.setForeground(Color.BLACK);
        removerIngredienteBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        removerIngredienteBtn.setForeground(Color.BLACK);
        
        adicionarIngredienteBtn.addActionListener(e -> adicionarIngrediente());
        removerIngredienteBtn.addActionListener(e -> removerIngrediente());
        
        botoesPanel.add(adicionarIngredienteBtn);
        botoesPanel.add(removerIngredienteBtn);
        botoesPanel.setMaximumSize(new Dimension(400, 40));
        
        addIngredientePanel.add(ingredienteComboPanel);
        addIngredientePanel.add(Box.createVerticalStrut(5));
        addIngredientePanel.add(detalhesPanel);
        addIngredientePanel.add(Box.createVerticalStrut(5));
        addIngredientePanel.add(botoesPanel);
        
        formPanel.add(addIngredientePanel);
        formPanel.add(Box.createVerticalStrut(10));
        
        ingredientesListModel = new DefaultListModel<>();
        ingredientesList = new JList<>(ingredientesListModel);
        ingredientesList.setFont(new Font("Arial", Font.PLAIN, 12));
        ingredientesList.setForeground(Color.BLACK);
        JScrollPane listaScroll = new JScrollPane(ingredientesList);
        listaScroll.setPreferredSize(new Dimension(400, 120));
        listaScroll.setMaximumSize(new Dimension(400, 120));
        formPanel.add(listaScroll);
        
        JButton salvarBtn = new JButton(modoEdicao ? "Atualizar Receita" : "Salvar Receita");
        salvarBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        salvarBtn.setPreferredSize(new Dimension(180, 40));
        salvarBtn.setFont(new Font("Arial", Font.BOLD, 14));
        salvarBtn.setBackground(new Color(70, 130, 180));
        salvarBtn.setForeground(Color.BLACK);
        salvarBtn.setFocusPainted(false);
        salvarBtn.addActionListener(e -> salvarReceita());
        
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
        panel.setMaximumSize(new Dimension(400, 50));
        return panel;
    }
    
    private JPanel criarCampoComLabelPequeno(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        jLabel.setForeground(Color.BLACK);
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        field.setForeground(Color.BLACK);
        panel.add(jLabel, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }
    
    private void carregarCombos() {
        try {
            tipoCombo.removeAllItems();
            tipoCombo.addItem("Selecione...");
            List<String> tipos = tipoRepo.listarNomes();
            for (String tipo : tipos) {
                tipoCombo.addItem(tipo);
            }
            
            gostoCombo.removeAllItems();
            gostoCombo.addItem("Selecione...");
            List<String> gostos = gostoRepo.listarNomes();
            for (String gosto : gostos) {
                gostoCombo.addItem(gosto);
            }
            
            ingredienteCombo.removeAllItems();
            ingredienteCombo.addItem("Selecione...");
            List<String> ingredientes = ingredienteRepo.listarNomes();
            for (String ingrediente : ingredientes) {
                ingredienteCombo.addItem(ingrediente);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + e.getMessage());
        }
    }
    
    private void carregarDados(String nomeReceita) {
        try {
            Receita receita = receitaRepo.buscarPorNome(nomeReceita);
            if (receita != null) {
                this.idEdicao = receita.getId();
                nomeField.setText(receita.getNome());
                
                if (receita.getTipo() != null) {
                    tipoCombo.setSelectedItem(receita.getTipo());
                }
                
                if (receita.getGosto() != null) {
                    gostoCombo.setSelectedItem(receita.getGosto());
                }
                
                descricaoField.setText(receita.getDescricao() != null ? receita.getDescricao() : "");
                precoField.setText(String.valueOf(receita.getPrecoMedio()));
                notaField.setText(receita.getNota() != null && receita.getNota() > 0 ? String.valueOf(receita.getNota()) : "");
                
                List<IngredienteReceita> ingredientes = receitaRepo.getIngredientesReceita(this.idEdicao);
                for (IngredienteReceita ingrediente : ingredientes) {
                    ingredientesListModel.addElement(ingrediente);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + e.getMessage());
        }
    }
    
    private void adicionarIngrediente() {
        String ingredienteSelecionado = (String) ingredienteCombo.getSelectedItem();
        String quantidade = quantidadeField.getText().trim();
        
        if ("Selecione...".equals(ingredienteSelecionado)) {
            JOptionPane.showMessageDialog(this, "Selecione um ingrediente!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (quantidade.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a quantidade!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String observacoes = observacoesField.getText().trim();
        IngredienteReceita novoIngrediente = new IngredienteReceita(ingredienteSelecionado, quantidade, observacoes);
        ingredientesListModel.addElement(novoIngrediente);
        
        quantidadeField.setText("");
        observacoesField.setText("");
        ingredienteCombo.setSelectedIndex(0);
    }
    
    private void removerIngrediente() {
        int selectedIndex = ingredientesList.getSelectedIndex();
        if (selectedIndex != -1) {
            ingredientesListModel.remove(selectedIndex);
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um ingrediente para remover!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void salvarReceita() {
        try {
            String nome = nomeField.getText().trim();
            String tipo = (String) tipoCombo.getSelectedItem();
            String gosto = (String) gostoCombo.getSelectedItem();
            String descricao = descricaoField.getText().trim();
            
            ValidacaoService.validarNome(nome);
            
            if ("Selecione...".equals(tipo)) {
                throw new IllegalArgumentException("Selecione um tipo!");
            }
            
            if ("Selecione...".equals(gosto)) {
                throw new IllegalArgumentException("Selecione um gosto!");
            }
            
            double precoMedio = ValidacaoService.validarPreco(precoField.getText(), true);
            Double nota = ValidacaoService.validarNota(notaField.getText());
            
            if (modoEdicao) {
                Receita receita = new Receita(idEdicao, nome, tipo, gosto, descricao, precoMedio, nota);
                receitaRepo.atualizar(receita);
                
                receitaRepo.limparIngredientes(idEdicao);
                for (int i = 0; i < ingredientesListModel.size(); i++) {
                    IngredienteReceita ingrediente = ingredientesListModel.getElementAt(i);
                    receitaRepo.adicionarIngrediente(idEdicao, ingrediente.getNome(), 
                                                     ingrediente.getQuantidade(), ingrediente.getObservacoes());
                }
                
                JOptionPane.showMessageDialog(this, "Receita atualizada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                Receita receita = new Receita(0, nome, tipo, gosto, descricao, precoMedio, nota);
                receitaRepo.salvar(receita);
                
                Receita receitaCriada = receitaRepo.buscarPorNome(nome);
                if (receitaCriada != null) {
                    for (int i = 0; i < ingredientesListModel.size(); i++) {
                        IngredienteReceita ingrediente = ingredientesListModel.getElementAt(i);
                        receitaRepo.adicionarIngrediente(receitaCriada.getId(), ingrediente.getNome(), 
                                                         ingrediente.getQuantidade(), ingrediente.getObservacoes());
                    }
                }
                
                JOptionPane.showMessageDialog(this, "Receita salva com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
            
            dispose();
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar receita: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}