package com.mycompany.pratonatelaw;

import com.mycompany.pratonatelaw.*;
import javax.swing.*;
import java.sql.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        try {
            DatabaseConnection.inicializarBanco();
            System.out.println("✅ Banco de dados inicializado com sucesso!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "❌ Erro ao conectar ao banco de dados!\n" + e.getMessage(),
                "Erro de Conexão", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        SwingUtilities.invokeLater(() -> {
            try {
                new Screen().setVisible(true);
                System.out.println("Aplicação iniciada com sucesso!");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Erro ao iniciar aplicação: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}