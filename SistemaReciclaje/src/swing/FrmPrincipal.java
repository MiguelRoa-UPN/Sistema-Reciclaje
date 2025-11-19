package swing;

import javax.swing.*;
import java.awt.*;

public class FrmPrincipal extends JFrame {
    public FrmPrincipal() {
        setTitle("SistemaReciclaje");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Usuarios", new FrmUsuario());
        tabs.addTab("Puntos de Acopio", new FrmPuntoAcopio());
        tabs.addTab("Reciclaje", new FrmReciclaje());
        tabs.addTab("Recompensas", new FrmRecompensa());

        add(tabs, BorderLayout.CENTER);
    }
}