package main;

import swing.FrmPrincipal;

import javax.swing.*;

public class SistemaReciclajeApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new FrmPrincipal().setVisible(true);
        });
    }
}