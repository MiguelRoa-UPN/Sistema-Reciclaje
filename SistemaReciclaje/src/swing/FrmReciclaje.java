package swing;


import dao.ReciclajeDAO;
import dao.UsuarioDAO;
import dao.PuntoAcopioDAO;
import modelo.Reciclaje;
import modelo.Usuario;
import modelo.PuntoAcopio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class FrmReciclaje extends JPanel {
    private JTextField txtId, txtMaterial, txtPeso;
    private JComboBox<UsuarioItem> cboUsuario;
    private JComboBox<PuntoItem> cboPunto;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar, btnCargar;
    private JTable tbl;
    private ReciclajeDAO reciclajeDAO = new ReciclajeDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private PuntoAcopioDAO puntoDAO = new PuntoAcopioDAO();

    public FrmReciclaje() {
        setLayout(new BorderLayout());

        // Formulario
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Registro de Reciclaje"));

        form.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        form.add(txtId);

        form.add(new JLabel("Usuario:"));
        cboUsuario = new JComboBox<>();
        form.add(cboUsuario);

        form.add(new JLabel("Punto de Acopio:"));
        cboPunto = new JComboBox<>();
        form.add(cboPunto);

        form.add(new JLabel("Material:"));
        txtMaterial = new JTextField();
        form.add(txtMaterial);

        form.add(new JLabel("Peso (kg):"));
        txtPeso = new JTextField();
        txtPeso.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isISOControl(c)) return;
                if (!Character.isDigit(c) && c != '.') {
                    e.consume();
                    JOptionPane.showMessageDialog(null, "Solo se permiten números en el peso");
                }
            }
        });
        form.add(txtPeso);

        add(form, BorderLayout.NORTH);

        // Panel intermedio con botones y tabla
        JPanel centro = new JPanel(new BorderLayout());

        // Botones alineados a la izquierda
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        btnCargar = new JButton("Cargar lista");
        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        botones.add(btnCargar);

        centro.add(botones, BorderLayout.NORTH);

        // Tabla
        tbl = new JTable(new DefaultTableModel(new Object[]{"ID", "Usuario", "Punto", "Material", "Peso", "Fecha"}, 0));
        centro.add(new JScrollPane(tbl), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        // Eventos
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnCargar.addActionListener(e -> {
            cargarTabla();
            cargarCombos(); // refresca combos al cargar lista
        });
        tbl.getSelectionModel().addListSelectionListener(e -> cargarSeleccion());

        cargarCombos();
    }

    private boolean camposVacios() {
        return cboUsuario.getSelectedItem() == null ||
               cboPunto.getSelectedItem() == null ||
               txtMaterial.getText().trim().isEmpty() ||
               txtPeso.getText().trim().isEmpty();
    }

    private void guardar() {
        if (camposVacios()) {
            JOptionPane.showMessageDialog(this, "Error: Completa todos los campos");
            return;
        }

        try {
            UsuarioItem u = (UsuarioItem) cboUsuario.getSelectedItem();
            PuntoItem p = (PuntoItem) cboPunto.getSelectedItem();
            String material = txtMaterial.getText().trim();
            double peso = Double.parseDouble(txtPeso.getText().trim());

            Reciclaje r = new Reciclaje(0, u.id, p.id, material, peso, null);

            if (reciclajeDAO.existeReciclajeInsertar(r)) {
                JOptionPane.showMessageDialog(this, "Error: Registro duplicado de reciclaje");
                return;
            }

            boolean ok = reciclajeDAO.insertar(r);
            JOptionPane.showMessageDialog(this, ok ? "Reciclaje registrado" : "No se pudo registrar");
            cargarTabla();
            cargarCombos(); // refresca combos después de guardar
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Peso inválido");
        }
    }

    private void actualizar() {
        if (camposVacios()) {
            JOptionPane.showMessageDialog(this, "Error: Completa todos los campos");
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText().trim());
            UsuarioItem u = (UsuarioItem) cboUsuario.getSelectedItem();
            PuntoItem p = (PuntoItem) cboPunto.getSelectedItem();
            String material = txtMaterial.getText().trim();
            double peso = Double.parseDouble(txtPeso.getText().trim());

            Reciclaje r = new Reciclaje(id, u.id, p.id, material, peso, null);

            if (reciclajeDAO.existeReciclajeActualizar(r)) {
                JOptionPane.showMessageDialog(this, "Error: Registro duplicado de reciclaje");
                return;
            }

            boolean ok = reciclajeDAO.actualizar(r);
            JOptionPane.showMessageDialog(this, ok ? "Reciclaje actualizado" : "No se pudo actualizar");
            cargarTabla();
            cargarCombos(); // refresca combos después de actualizar
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID/Peso inválido");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            boolean ok = reciclajeDAO.eliminar(id);
            JOptionPane.showMessageDialog(this, ok ? "Reciclaje eliminado" : "No se pudo eliminar");
            cargarTabla();
            cargarCombos(); // refresca combos después de eliminar
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtMaterial.setText("");
        txtPeso.setText("");
    }

    private void cargarTabla() {
        DefaultTableModel m = (DefaultTableModel) tbl.getModel();
        m.setRowCount(0);
        for (Reciclaje r : reciclajeDAO.listar()) {
            Usuario u = usuarioDAO.obtenerPorId(r.getUsuarioId());
            PuntoAcopio p = puntoDAO.obtenerPorId(r.getPuntoAcopioId());
            m.addRow(new Object[]{
                    r.getId(),
                    u != null ? u.getNombre() : r.getUsuarioId(),
                    p != null ? p.getNombre() : r.getPuntoAcopioId(),
                    r.getMaterial(),
                    r.getPesoKg(),
                    r.getFecha()
            });
        }
    }

    private void cargarSeleccion() {
        int row = tbl.getSelectedRow();
        if (row >= 0) {
            txtId.setText(String.valueOf(tbl.getValueAt(row, 0)));
            txtMaterial.setText(String.valueOf(tbl.getValueAt(row, 3)));
            txtPeso.setText(String.valueOf(tbl.getValueAt(row, 4)));
        }
    }

    // Helpers para combos
    static class UsuarioItem {
        int id; String nombre;
        UsuarioItem(int id, String nombre) { this.id = id; this.nombre = nombre; }
        public String toString() { return nombre; }
    }

    static class PuntoItem {
        int id; String nombre;
        PuntoItem(int id, String nombre) { this.id = id; this.nombre = nombre; }
        public String toString() { return nombre; }
    }

    private void cargarCombos() {
        cboUsuario.removeAllItems();
        for (Usuario u : usuarioDAO.listar()) {
            cboUsuario.addItem(new UsuarioItem(u.getId(), u.getNombre()));
        }

        cboPunto.removeAllItems();
        for (PuntoAcopio p : puntoDAO.listar()) {
            cboPunto.addItem(new PuntoItem(p.getId(), p.getNombre()));
        }
    }
}
