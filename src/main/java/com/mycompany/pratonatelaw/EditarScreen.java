package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.*;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class EditarScreen extends JFrame {
    private JComboBox<String> categoriaCombo;
    private JComboBox<String> itemCombo;
    
    private ReceitaRepository receitaRepo;
    private IngredienteRepository ingredienteRepo;
    private GostoRepository gostoRepo;
    private TipoRepository tipoRepo;
    
    public EditarScreen() {
        this.receitaRepo = new ReceitaRepository();
        this.ingredienteRepo = new IngredienteRepository();
        this.gostoRepo = new GostoRepository();
        this.tipoRepo = new TipoRepository();
        
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Editar/Excluir");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titulo = new JLabel("Editar/Excluir");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.BLACK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel categoriaPanel = new JPanel();
        categoriaPanel.setLayout(new BoxLayout(categoriaPanel, BoxLayout.Y_AXIS));
        categoriaPanel.setBorder(BorderFactory.createTitledBorder("Categoria"));
        
        JPanel categoriaRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel categoriaLabel = new JLabel("Categoria:");
        categoriaLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        categoriaLabel.setForeground(Color.BLACK);
        
        categoriaCombo = new JComboBox<>(new String[]{
            "Selecione...", "Receita", "Ingrediente", "Gosto", "Tipo"
        });
        categoriaCombo.setPreferredSize(new Dimension(150, 25));
        categoriaCombo.setForeground(Color.BLACK);
        
        categoriaRow.add(categoriaLabel);
        categoriaRow.add(Box.createHorizontalStrut(10));
        categoriaRow.add(categoriaCombo);
        categoriaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel itemRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel itemLabel = new JLabel("Item:");
        itemLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        itemLabel.setForeground(Color.BLACK);
        
        itemCombo = new JComboBox<>(new String[]{
            "Selecione primeiro a categoria..."
        });
        itemCombo.setPreferredSize(new Dimension(200, 25));
        itemCombo.setForeground(Color.BLACK);
        
        itemRow.add(itemLabel);
        itemRow.add(Box.createHorizontalStrut(38));
        itemRow.add(itemCombo);
        itemRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        categoriaPanel.add(Box.createVerticalStrut(10));
        categoriaPanel.add(categoriaRow);
        categoriaPanel.add(Box.createVerticalStrut(10));
        categoriaPanel.add(itemRow);
        categoriaPanel.add(Box.createVerticalStrut(10));
        
        JButton atualizarBtn = new JButton("Atualizar Lista");
        atualizarBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        atualizarBtn.setPreferredSize(new Dimension(140, 30));
        atualizarBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        atualizarBtn.setBackground(new Color(100, 149, 237));
        atualizarBtn.setForeground(Color.BLACK);
        atualizarBtn.setFocusPainted(false);
        
        atualizarBtn.addActionListener(e -> {
            String categoriaSelecionada = (String) categoriaCombo.getSelectedItem();
            if (!"Selecione...".equals(categoriaSelecionada)) {
                atualizarItensCombo(categoriaSelecionada);
                JOptionPane.showMessageDialog(this, "Lista atualizada!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        JPanel atualizarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atualizarPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        atualizarPanel.add(atualizarBtn);
        
        JPanel botoesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton editarBtn = new JButton("Editar");
        editarBtn.setPreferredSize(new Dimension(120, 35));
        editarBtn.setFont(new Font("Arial", Font.BOLD, 12));
        editarBtn.setBackground(new Color(70, 130, 180));
        editarBtn.setForeground(Color.BLACK);
        editarBtn.setFocusPainted(false);
        
        JButton excluirBtn = new JButton("Excluir");
        excluirBtn.setPreferredSize(new Dimension(120, 35));
        excluirBtn.setFont(new Font("Arial", Font.BOLD, 12));
        excluirBtn.setBackground(new Color(220, 80, 80));
        excluirBtn.setForeground(Color.BLACK);
        excluirBtn.setFocusPainted(false);
        
        botoesPanel.add(editarBtn);
        botoesPanel.add(Box.createHorizontalStrut(10));
        botoesPanel.add(excluirBtn);
        
        categoriaCombo.addActionListener(e -> {
            String categoriaSelecionada = (String) categoriaCombo.getSelectedItem();
            if (!"Selecione...".equals(categoriaSelecionada)) {
                atualizarItensCombo(categoriaSelecionada);
            } else {
                itemCombo.removeAllItems();
                itemCombo.addItem("Selecione primeiro a categoria...");
            }
        });
        
        editarBtn.addActionListener(e -> {
            String categoria = (String) categoriaCombo.getSelectedItem();
            String item = (String) itemCombo.getSelectedItem();
            
            if (validarSelecao(categoria, item)) {
                abrirTelaEdicao(categoria, item);
            }
        });
        
        excluirBtn.addActionListener(e -> {
            String categoria = (String) categoriaCombo.getSelectedItem();
            String item = (String) itemCombo.getSelectedItem();
            
            if (validarSelecao(categoria, item)) {
                excluirItem(categoria, item);
            }
        });
        
        mainPanel.add(titulo);
        mainPanel.add(Box.createVerticalStrut(25));
        mainPanel.add(categoriaPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(atualizarPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(botoesPanel);
        mainPanel.add(Box.createVerticalStrut(25));
        
        add(mainPanel);
    }
    
    private boolean validarSelecao(String categoria, String item) {
        if ("Selecione...".equals(categoria)) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, selecione uma categoria.", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        if (item == null || item.isEmpty() || 
            "Selecione primeiro a categoria...".equals(item) || 
            "Nenhum item encontrado".equals(item) ||
            "Erro ao carregar".equals(item)) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, selecione um item valido.", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private void atualizarItensCombo(String categoria) {
        itemCombo.removeAllItems();
        
        try {
            List<String> itens = null;
            
            switch (categoria) {
                case "Receita":
                    itens = receitaRepo.listarNomes();
                    break;
                case "Ingrediente":
                    itens = ingredienteRepo.listarNomes();
                    break;
                case "Gosto":
                    itens = gostoRepo.listarNomes();
                    break;
                case "Tipo":
                    itens = tipoRepo.listarNomes();
                    break;
                default:
                    itemCombo.addItem("Selecione primeiro a categoria...");
                    return;
            }
            
            if (itens != null && !itens.isEmpty()) {
                for (String item : itens) {
                    itemCombo.addItem(item);
                }
            } else {
                itemCombo.addItem("Nenhum item encontrado");
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar itens: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            itemCombo.addItem("Erro ao carregar");
        }
    }
    
    private void abrirTelaEdicao(String categoria, String item) {
        try {
            boolean itemExiste = false;
            
            switch (categoria) {
                case "Receita":
                    Receita receita = receitaRepo.buscarPorNome(item);
                    if (receita != null) {
                        new ReceitaScreen(item).setVisible(true);
                        itemExiste = true;
                    }
                    break;
                    
                case "Ingrediente":
                    Ingrediente ingrediente = ingredienteRepo.buscarPorNome(item);
                    if (ingrediente != null) {
                        new IngredienteScreen(item).setVisible(true);
                        itemExiste = true;
                    }
                    break;
                    
                case "Gosto":
                    Gosto gosto = gostoRepo.buscarPorNome(item);
                    if (gosto != null) {
                        new GostoScreen(item).setVisible(true);
                        itemExiste = true;
                    }
                    break;
                    
                case "Tipo":
                    Tipo tipo = tipoRepo.buscarPorNome(item);
                    if (tipo != null) {
                        new TipoScreen(item).setVisible(true);
                        itemExiste = true;
                    }
                    break;
            }
            
            if (itemExiste) {
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    categoria + " nao encontrado(a)!", 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao abrir edicao: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void excluirItem(String categoria, String item) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "<html><b>Tem certeza que deseja excluir?</b><br><br>" +
            "Categoria: " + categoria + "<br>" +
            "Item: " + item + "</html>",
            "Confirmar Exclusao",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean sucesso = false;
                String mensagemSucesso = "";
                
                switch (categoria) {
                    case "Receita":
                        sucesso = receitaRepo.excluirLogico(item);
                        mensagemSucesso = "Receita excluida com sucesso!";
                        break;
                        
                    case "Ingrediente":
                        if (ingredienteRepo.isEmUso(item)) {
                            JOptionPane.showMessageDialog(this, 
                                "Nao e possivel excluir este ingrediente pois esta sendo usado em receitas!", 
                                "Erro", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        sucesso = ingredienteRepo.excluirLogico(item);
                        mensagemSucesso = "Ingrediente excluido com sucesso!";
                        break;
                        
                    case "Gosto":
                        if (gostoRepo.isEmUso(item)) {
                            JOptionPane.showMessageDialog(this, 
                                "Nao e possivel excluir este gosto pois esta sendo usado por ingredientes!", 
                                "Erro", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        sucesso = gostoRepo.excluirLogico(item);
                        mensagemSucesso = "Gosto excluido com sucesso!";
                        break;
                        
                    case "Tipo":
                        if (tipoRepo.isEmUso(item)) {
                            JOptionPane.showMessageDialog(this, 
                                "Nao e possivel excluir este tipo pois esta sendo usado por receitas!", 
                                "Erro", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        sucesso = tipoRepo.excluirLogico(item);
                        mensagemSucesso = "Tipo excluido com sucesso!";
                        break;
                }
                
                if (sucesso) {
                    JOptionPane.showMessageDialog(this, mensagemSucesso, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    atualizarItensCombo(categoria);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        categoria + " nao encontrado(a)!", 
                        "Erro", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Erro ao excluir item: " + e.getMessage(), 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}