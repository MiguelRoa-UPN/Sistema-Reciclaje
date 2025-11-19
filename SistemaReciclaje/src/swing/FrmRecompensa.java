package swing;

import dao.RecompensaDAO;
import dao.UsuarioDAO;
import modelo.Recompensa;
import modelo.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FrmRecompensa extends JPanel {
    private JTextField txtId, txtDescripcion, txtPuntos;
    private JComboBox<UsuarioItem> cboUsuario;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar, btnCargar;
    private JTable tbl;
    private RecompensaDAO recompensaDAO = new RecompensaDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public FrmRecompensa() {
        setLayout(new BorderLayout());

        // Formulario
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Registro de Recompensas"));

        form.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false); // ID automático
        form.add(txtId);

        form.add(new JLabel("Usuario:"));
        cboUsuario = new JComboBox<>();
        form.add(cboUsuario);

        form.add(new JLabel("Descripción:"));
        txtDescripcion = new JTextField();
        form.add(txtDescripcion);

        form.add(new JLabel("Puntos requeridos:"));
        txtPuntos = new JTextField();
        form.add(txtPuntos);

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
        tbl = new JTable(new DefaultTableModel(new Object[]{"ID", "Usuario", "Descripción", "Puntos requeridos"}, 0));
        centro.add(new JScrollPane(tbl), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        // Eventos
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnCargar.addActionListener(e -> {
            cargarTabla();
            cargarUsuarios(); // refresca usuarios automáticamente
        });
        tbl.getSelectionModel().addListSelectionListener(e -> cargarSeleccion());

        cargarUsuarios();
    }

    private boolean camposVacios() {
        return cboUsuario.getSelectedItem() == null ||
               txtDescripcion.getText().trim().isEmpty() ||
               txtPuntos.getText().trim().isEmpty();
    }

    private void guardar() {
        if (camposVacios()) {
            JOptionPane.showMessageDialog(this, "Error: Completa todos los campos");
            return;
        }

        try {
            UsuarioItem u = (UsuarioItem) cboUsuario.getSelectedItem();
            String descripcion = txtDescripcion.getText().trim();
            int puntosRequeridos = Integer.parseInt(txtPuntos.getText().trim());

            Recompensa r = new Recompensa(0, u.id, descripcion, puntosRequeridos);

            if (recompensaDAO.existeRecompensaInsertar(r)) {
                JOptionPane.showMessageDialog(this, "Error: El usuario ya tiene una recompensa registrada");
                return;
            }

            boolean ok = recompensaDAO.insertar(r);
            JOptionPane.showMessageDialog(this, ok ? "Recompensa registrada" : "No se pudo registrar");
            cargarTabla();
            cargarUsuarios();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Puntos inválidos");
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
            String descripcion = txtDescripcion.getText().trim();
            int puntosRequeridos = Integer.parseInt(txtPuntos.getText().trim());

            Recompensa r = new Recompensa(id, u.id, descripcion, puntosRequeridos);

            if (recompensaDAO.existeRecompensaActualizar(r)) {
                JOptionPane.showMessageDialog(this, "Error: El usuario ya tiene una recompensa registrada");
                return;
            }

            boolean ok = recompensaDAO.actualizar(r);
            JOptionPane.showMessageDialog(this, ok ? "Recompensa actualizada" : "No se pudo actualizar");
            cargarTabla();
            cargarUsuarios();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID/Puntos inválidos");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            boolean ok = recompensaDAO.eliminar(id);
            JOptionPane.showMessageDialog(this, ok ? "Recompensa eliminada" : "No se pudo eliminar");
            cargarTabla();
            cargarUsuarios();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtDescripcion.setText("");
        txtPuntos.setText("");
    }

    private void cargarTabla() {
        DefaultTableModel m = (DefaultTableModel) tbl.getModel();
        m.setRowCount(0);
        for (Recompensa r : recompensaDAO.listar()) {
            Usuario u = usuarioDAO.obtenerPorId(r.getUsuarioId());
            m.addRow(new Object[]{
                    r.getId(),
                    u != null ? u.getNombre() : r.getUsuarioId(),
                    r.getDescripcion(),
                    r.getPuntosRequeridos()
            });
        }
    }

    private void cargarSeleccion() {
        int row = tbl.getSelectedRow();
        if (row >= 0) {
            txtId.setText(String.valueOf(tbl.getValueAt(row, 0)));
            txtDescripcion.setText(String.valueOf(tbl.getValueAt(row, 2)));
            txtPuntos.setText(String.valueOf(tbl.getValueAt(row, 3)));
        }
    }

    // Helper para combo de usuarios
    static class UsuarioItem {
        int id; String nombre;
        UsuarioItem(int id, String nombre) { this.id = id; this.nombre = nombre; }
        public String toString() { return nombre; }
    }

    private void cargarUsuarios() {
        cboUsuario.removeAllItems();
        List<Usuario> usuarios = usuarioDAO.listar();
        for (Usuario u : usuarios) {
            cboUsuario.addItem(new UsuarioItem(u.getId(), u.getNombre()));
        }
    }
}
