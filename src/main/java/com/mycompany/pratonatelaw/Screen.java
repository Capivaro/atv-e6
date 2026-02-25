package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.*;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class Screen extends JFrame {
    private List<Receita> receitas;
    private JPanel receitasPanel;
    private JLabel precoTotalLabel;
    private JLabel saldoLabel;
    private JTextField saldoField;
    private JComboBox<String> tipoComboFiltro, gostoComboFiltro, notaComboFiltro;
    private JTextField precoMaxField;
    private double precoTotal = 0.0;
    private double saldoDisponivel = 0.0;
    
    private ReceitaRepository receitaRepo;
    private TipoRepository tipoRepo;
    private GostoRepository gostoRepo;
    
    public Screen() {
        this.receitaRepo = new ReceitaRepository();
        this.tipoRepo = new TipoRepository();
        this.gostoRepo = new GostoRepository();
        initializeUI();
        carregarSaldoDoBanco();
        carregarReceitas();
    }
    
    private void initializeUI() {
        setTitle("Prato Na Tela - My Food List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 1000);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titulo = new JLabel("🍽️ My Food List");
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(new Color(70, 130, 180));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel filtrosPanel = criarPanelFiltros();
        JPanel saldoTotalPanel = criarPanelSaldoTotal();
        JPanel receitasContainer = criarPanelReceitas();
        JPanel categoriasPanel = criarCategoriasPanel();
        
        mainPanel.add(titulo);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(filtrosPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(saldoTotalPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(receitasContainer);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(categoriasPanel);
        
        add(mainPanel);
    }
    
    private JPanel criarPanelFiltros() {
        JPanel filtrosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtrosPanel.setBorder(BorderFactory.createTitledBorder("Filtros"));
        filtrosPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        tipoComboFiltro = new JComboBox<>();
        tipoComboFiltro.addItem("Todos");
        
        gostoComboFiltro = new JComboBox<>();
        gostoComboFiltro.addItem("Todos");
        
        notaComboFiltro = new JComboBox<>(new String[]{"Todas", "1", "2", "3", "4", "5"});
        precoMaxField = new JTextField(8);
        
        JButton filtrarBtn = new JButton("Filtrar");
        filtrarBtn.setBackground(new Color(70, 130, 180));
        filtrarBtn.setForeground(Color.BLACK); 
        filtrarBtn.addActionListener(e -> aplicarFiltros());
        
        JButton limparBtn = new JButton("Limpar");
        limparBtn.setBackground(new Color(169, 169, 169));
        limparBtn.setForeground(Color.BLACK); 
        limparBtn.addActionListener(e -> limparFiltros());
        
        carregarCombosFiltro();
        
        filtrosPanel.add(new JLabel("Tipo:"));
        filtrosPanel.add(tipoComboFiltro);
        filtrosPanel.add(Box.createHorizontalStrut(10));
        filtrosPanel.add(new JLabel("Gosto:"));
        filtrosPanel.add(gostoComboFiltro);
        filtrosPanel.add(Box.createHorizontalStrut(10));
        filtrosPanel.add(new JLabel("Nota mínima:"));
        filtrosPanel.add(notaComboFiltro);
        filtrosPanel.add(Box.createHorizontalStrut(10));
        filtrosPanel.add(new JLabel("Preço máx R$:"));
        filtrosPanel.add(precoMaxField);
        filtrosPanel.add(Box.createHorizontalStrut(10));
        filtrosPanel.add(filtrarBtn);
        filtrosPanel.add(limparBtn);
        
        return filtrosPanel;
    }
    
    private JPanel criarPanelSaldoTotal() {
        JPanel saldoTotalPanel = new JPanel();
        saldoTotalPanel.setLayout(new BoxLayout(saldoTotalPanel, BoxLayout.Y_AXIS));
        saldoTotalPanel.setBorder(BorderFactory.createTitledBorder(" Saldo e Total"));
        saldoTotalPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel saldoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        saldoPanel.setBackground(new Color(240, 248, 255));
        saldoPanel.add(new JLabel("Saldo Disponível: R$"));
        saldoField = new JTextField(10);
        saldoField.setText(String.format("%.2f", saldoDisponivel));
        saldoField.setFont(new Font("Arial", Font.BOLD, 14));
        saldoField.setForeground(new Color(0, 100, 0));
        
        JButton atualizarSaldoBtn = new JButton("Atualizar Saldo");
        atualizarSaldoBtn.setBackground(new Color(60, 179, 113));
        atualizarSaldoBtn.setForeground(Color.BLACK); 
        atualizarSaldoBtn.addActionListener(e -> atualizarSaldo());
        
        saldoPanel.add(saldoField);
        saldoPanel.add(atualizarSaldoBtn);
        
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.setBackground(new Color(255, 255, 240));
        totalPanel.add(new JLabel("Total Selecionado:"));
        precoTotalLabel = new JLabel("R$ 0,00");
        precoTotalLabel.setFont(new Font("Arial", Font.BOLD, 20));
        precoTotalLabel.setForeground(Color.BLUE);
        totalPanel.add(precoTotalLabel);
        
        saldoLabel = new JLabel(" ");
        saldoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        saldoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        saldoTotalPanel.add(saldoPanel);
        saldoTotalPanel.add(totalPanel);
        saldoTotalPanel.add(Box.createVerticalStrut(5));
        saldoTotalPanel.add(saldoLabel);
        
        return saldoTotalPanel;
    }
    
    private JPanel criarPanelReceitas() {
        JPanel receitasContainer = new JPanel();
        receitasContainer.setLayout(new BoxLayout(receitasContainer, BoxLayout.Y_AXIS));
        receitasContainer.setBorder(BorderFactory.createTitledBorder("? Receitas Disponíveis"));
        
        receitasPanel = new JPanel();
        receitasPanel.setLayout(new BoxLayout(receitasPanel, BoxLayout.Y_AXIS));
        
        JScrollPane scrollPane = new JScrollPane(receitasPanel);
        scrollPane.setPreferredSize(new Dimension(850, 450));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        receitasContainer.add(scrollPane);
        return receitasContainer;
    }
    
    private JPanel criarCategoriasPanel() {
        JPanel categoriasPanel = new JPanel();
        categoriasPanel.setLayout(new BoxLayout(categoriasPanel, BoxLayout.Y_AXIS));
        categoriasPanel.setBorder(BorderFactory.createTitledBorder("⚙️ Gerenciamento"));
        
        JPanel cadastroPanel = new JPanel();
        cadastroPanel.setLayout(new BoxLayout(cadastroPanel, BoxLayout.Y_AXIS));
        cadastroPanel.setBorder(BorderFactory.createTitledBorder("➕ Cadastro"));
        cadastroPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel botoesCadastroPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesCadastroPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton receitaBtn = createMenuButton("Receita", new Color(70, 130, 180));
        JButton ingredienteBtn = createMenuButton("Ingrediente", new Color(100, 149, 237));
        JButton gostoBtn = createMenuButton("Gosto", new Color(135, 206, 250));
        JButton tipoBtn = createMenuButton("Tipo", new Color(176, 224, 230));
        
        botoesCadastroPanel.add(receitaBtn);
        botoesCadastroPanel.add(ingredienteBtn);
        botoesCadastroPanel.add(gostoBtn);
        botoesCadastroPanel.add(tipoBtn);
        
        cadastroPanel.add(Box.createVerticalStrut(8));
        cadastroPanel.add(botoesCadastroPanel);
        
        JPanel editarPanel = new JPanel();
        editarPanel.setLayout(new BoxLayout(editarPanel, BoxLayout.Y_AXIS));
        editarPanel.setBorder(BorderFactory.createTitledBorder("✏️ Editar/Excluir"));
        editarPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel botoesEditarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesEditarPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton editarBtn = createMenuButton("Editar/Excluir", new Color(255, 165, 0));
        JButton atualizarBtn = createMenuButton("Atualizar Lista", new Color(0, 150, 136));
        
        botoesEditarPanel.add(editarBtn);
        botoesEditarPanel.add(atualizarBtn);
        
        editarPanel.add(Box.createVerticalStrut(8));
        editarPanel.add(botoesEditarPanel);
        
        receitaBtn.addActionListener(e -> new ReceitaScreen().setVisible(true));
        ingredienteBtn.addActionListener(e -> new IngredienteScreen().setVisible(true));
        gostoBtn.addActionListener(e -> new GostoScreen().setVisible(true));
        tipoBtn.addActionListener(e -> new TipoScreen().setVisible(true));
        editarBtn.addActionListener(e -> new EditarScreen().setVisible(true));
        atualizarBtn.addActionListener(e -> {
            carregarReceitas();
            JOptionPane.showMessageDialog(this, "Lista de receitas atualizada!");
        });
        
        categoriasPanel.add(cadastroPanel);
        categoriasPanel.add(Box.createVerticalStrut(15));
        categoriasPanel.add(editarPanel);
        
        return categoriasPanel;
    }
    
    private JButton createMenuButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(130, 40));
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK); 
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void carregarCombosFiltro() {
        try {
            tipoComboFiltro.removeAllItems();
            tipoComboFiltro.addItem("Todos");
            List<String> tipos = tipoRepo.listarNomes();
            for (String tipo : tipos) {
                tipoComboFiltro.addItem(tipo);
            }
            
            gostoComboFiltro.removeAllItems();
            gostoComboFiltro.addItem("Todos");
            List<String> gostos = gostoRepo.listarNomes();
            for (String gosto : gostos) {
                gostoComboFiltro.addItem(gosto);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar filtros: " + e.getMessage());
        }
    }
    
    private void carregarReceitas() {
        try {
            receitas = receitaRepo.buscarComFiltros(null, null, null, null);
            atualizarListaReceitas();
            carregarCombosFiltro(); 
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar receitas: " + e.getMessage());
        }
    }
    
    private void aplicarFiltros() {
        try {
            String tipoFiltro = tipoComboFiltro.getSelectedItem().equals("Todos") ? null : (String) tipoComboFiltro.getSelectedItem();
            String gostoFiltro = gostoComboFiltro.getSelectedItem().equals("Todos") ? null : (String) gostoComboFiltro.getSelectedItem();
            Double notaFiltro = notaComboFiltro.getSelectedItem().equals("Todas") ? null : Double.parseDouble((String) notaComboFiltro.getSelectedItem());
            Double precoFiltro = null;
            
            try {
                if (!precoMaxField.getText().isEmpty()) {
                    precoFiltro = Double.parseDouble(precoMaxField.getText());
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Preço deve ser um número válido!");
                return;
            }
            
            receitas = receitaRepo.buscarComFiltros(tipoFiltro, gostoFiltro, notaFiltro, precoFiltro);
            atualizarListaReceitas();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao filtrar receitas: " + e.getMessage());
        }
    }
    
    private void limparFiltros() {
        tipoComboFiltro.setSelectedItem("Todos");
        gostoComboFiltro.setSelectedItem("Todos");
        notaComboFiltro.setSelectedItem("Todas");
        precoMaxField.setText("");
        carregarReceitas();
    }
    
    private void atualizarListaReceitas() {
        receitasPanel.removeAll();
        precoTotal = 0.0;
        precoTotalLabel.setText("R$ 0,00");
        
        if (receitas.isEmpty()) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.add(new JLabel("🍽️ Nenhuma receita encontrada"));
            receitasPanel.add(emptyPanel);
        } else {
            for (Receita receita : receitas) {
                JPanel receitaPanel = createReceitaPanel(receita);
                receitasPanel.add(receitaPanel);
                receitasPanel.add(Box.createVerticalStrut(10));
            }
        }
        
        receitasPanel.revalidate();
        receitasPanel.repaint();
    }
    
    private JPanel createReceitaPanel(Receita receita) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(receita.isSelecionada() ? Color.BLUE : Color.LIGHT_GRAY, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(receita.isSelecionada() ? new Color(220, 240, 255) : Color.WHITE);
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JCheckBox selecionarCheck = new JCheckBox(receita.getNome());
        selecionarCheck.setSelected(receita.isSelecionada());
        selecionarCheck.setFont(new Font("Arial", Font.BOLD, 16));
        selecionarCheck.setForeground(new Color(70, 130, 180));
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(0, 2, 10, 5));
        infoPanel.setBackground(panel.getBackground());
        
        JLabel tipoLabel = new JLabel("🏷️ Tipo: " + (receita.getTipo() != null ? receita.getTipo() : "N/A"));
        JLabel gostoLabel = new JLabel("? Gosto: " + (receita.getGosto() != null ? receita.getGosto() : "N/A"));
        JLabel precoLabel = new JLabel("? Preço: R$ " + String.format("%.2f", receita.getPrecoMedio()));
        
        String estrelas = "";
        if (receita.getNota() != null && receita.getNota() > 0) {
            for (int i = 0; i < (int)receita.getNota().doubleValue(); i++) {
                estrelas += "⭐ ";
            }
        }
        JLabel notaLabel = new JLabel("? Nota: " + (receita.getNota() != null && receita.getNota() > 0 ? 
                                      estrelas + String.format(" (%.1f)", receita.getNota()) : "N/A"));
        
        tipoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gostoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        precoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        notaLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        notaLabel.setForeground(new Color(255, 140, 0));
        
        infoPanel.add(tipoLabel);
        infoPanel.add(gostoLabel);
        infoPanel.add(precoLabel);
        infoPanel.add(notaLabel);
        
        JLabel descLabel = new JLabel("<html><body style='width: 800px'> " + 
            (receita.getDescricao() != null && !receita.getDescricao().isEmpty() ? 
             receita.getDescricao() : "Sem descrição") + "</body></html>");
        descLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        descLabel.setForeground(Color.DARK_GRAY);
        
        JPanel ingredientesPanel = new JPanel();
        ingredientesPanel.setLayout(new BoxLayout(ingredientesPanel, BoxLayout.Y_AXIS));
        ingredientesPanel.setBackground(panel.getBackground());
        ingredientesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        if (!receita.getIngredientes().isEmpty()) {
            JLabel ingredientesLabel = new JLabel("Ingredientes:");
            ingredientesLabel.setFont(new Font("Arial", Font.BOLD, 12));
            ingredientesLabel.setForeground(new Color(0, 100, 0));
            ingredientesPanel.add(ingredientesLabel);
            
            for (IngredienteReceita ingrediente : receita.getIngredientes()) {
                JLabel ingredienteLabel = new JLabel("  • " + ingrediente.getNome() + 
                    " - " + ingrediente.getQuantidade() +
                    (ingrediente.getObservacoes() != null && !ingrediente.getObservacoes().isEmpty() ? 
                     " (" + ingrediente.getObservacoes() + ")" : ""));
                ingredienteLabel.setFont(new Font("Arial", Font.PLAIN, 11));
                ingredienteLabel.setForeground(Color.DARK_GRAY);
                ingredientesPanel.add(ingredienteLabel);
            }
        } else {
            JLabel semIngredientesLabel = new JLabel("  Sem ingredientes cadastrados");
            semIngredientesLabel.setFont(new Font("Arial", Font.ITALIC, 11));
            semIngredientesLabel.setForeground(Color.GRAY);
            ingredientesPanel.add(semIngredientesLabel);
        }
        
        selecionarCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ingredientesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        selecionarCheck.addActionListener(e -> {
            receita.setSelecionada(selecionarCheck.isSelected());
            panel.setBackground(receita.isSelecionada() ? new Color(220, 240, 255) : Color.WHITE);
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(receita.isSelecionada() ? Color.BLUE : Color.LIGHT_GRAY, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
            atualizarPrecoTotal();
        });
        
        panel.add(selecionarCheck);
        panel.add(Box.createVerticalStrut(8));
        panel.add(infoPanel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(descLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(ingredientesPanel);
        
        return panel;
    }
    
    private void atualizarPrecoTotal() {
        precoTotal = 0.0;
        for (Receita receita : receitas) {
            if (receita.isSelecionada()) {
                precoTotal += receita.getPrecoMedio();
            }
        }
        
        precoTotalLabel.setText(String.format("R$ %.2f", precoTotal));
        
        if (precoTotal > saldoDisponivel) {
            precoTotalLabel.setForeground(Color.RED);
            saldoLabel.setText("⚠️ Saldo insuficiente! Disponível: R$ " + String.format("%.2f", saldoDisponivel));
            saldoLabel.setForeground(Color.RED);
        } else {
            precoTotalLabel.setForeground(new Color(0, 150, 0));
            double resto = saldoDisponivel - precoTotal;
            saldoLabel.setText("✅ Saldo suficiente. Restante: R$ " + String.format("%.2f", resto));
            saldoLabel.setForeground(new Color(0, 150, 0));
        }
    }
    
    private void atualizarSaldo() {
        try {
            double novoSaldo = Double.parseDouble(saldoField.getText().trim().replace(",", "."));
            if (novoSaldo < 0) {
                JOptionPane.showMessageDialog(this, "Saldo não pode ser negativo!");
                return;
            }
            saldoDisponivel = novoSaldo;
            salvarSaldoNoBanco();
            atualizarPrecoTotal();
            JOptionPane.showMessageDialog(this, 
                "✅ Saldo atualizado com sucesso!\nNovo saldo: R$ " + String.format("%.2f", saldoDisponivel),
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor inválido para saldo! Use formato: 0.00");
        }
    }
    
    private void carregarSaldoDoBanco() {
        try (java.sql.Connection conn = com.mycompany.pratonatelaw.DatabaseConnection.getConnection()) {
            String sql = "SELECT valor FROM configuracoes WHERE chave = 'saldo'";
            java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
            java.sql.ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                saldoDisponivel = rs.getDouble("valor");
                saldoField.setText(String.format("%.2f", saldoDisponivel));
            }
        } catch (SQLException e) {
        }
    }
    
    private void salvarSaldoNoBanco() {
        try (java.sql.Connection conn = com.mycompany.pratonatelaw.DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO configuracoes (chave, valor) VALUES ('saldo', ?) " +
                        "ON DUPLICATE KEY UPDATE valor = ?";
            java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, saldoDisponivel);
            stmt.setDouble(2, saldoDisponivel);
            stmt.executeUpdate();
        } catch (SQLException e) {
        }
    }
}