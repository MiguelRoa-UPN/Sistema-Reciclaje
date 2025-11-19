package swing;

import dao.UsuarioDAO;
import modelo.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class FrmUsuario extends JPanel {
    private JTextField txtId, txtNombre, txtEmail, txtDni, txtPuntos;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar, btnCargar;
    private JTable tblUsuarios;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public FrmUsuario() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Usuario"));

        // ID automático (no editable)
        form.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        form.add(txtId);

        // Nombre (solo letras)
        form.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        txtNombre.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                // Permitir borrar y teclas de control
                if (Character.isISOControl(c)) return;
                // Validar letras y espacios
                if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
                    e.consume();
                    JOptionPane.showMessageDialog(null, "Solo se permiten letras en el nombre");
                }
            }
        });
        form.add(txtNombre);

        // Email
        form.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        form.add(txtEmail);

        // DNI (solo números)
        form.add(new JLabel("DNI:"));
        txtDni = new JTextField();
        txtDni.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isISOControl(c)) return; // permitir borrar
                if (!Character.isDigit(c)) {
                    e.consume();
                    JOptionPane.showMessageDialog(null, "Solo se permiten números en el DNI");
                }
            }
        });
        form.add(txtDni);

        // Puntos acumulados
        form.add(new JLabel("Puntos acumulados:"));
        txtPuntos = new JTextField("0");
        form.add(txtPuntos);

        // Botones
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        btnCargar = new JButton("Cargar lista");
        acciones.add(btnGuardar); acciones.add(btnActualizar); acciones.add(btnEliminar);
        acciones.add(btnLimpiar); acciones.add(btnCargar);

        add(form, BorderLayout.NORTH);
        add(acciones, BorderLayout.CENTER);

        // Tabla
        tblUsuarios = new JTable(new DefaultTableModel(new Object[]{"ID","Nombre","Email","DNI","Puntos"},0));
        add(new JScrollPane(tblUsuarios), BorderLayout.SOUTH);

        // Eventos
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnCargar.addActionListener(e -> cargarTabla());
        tblUsuarios.getSelectionModel().addListSelectionListener(e -> cargarSeleccion());
    }

    private boolean camposVacios() {
        if (txtNombre.getText().trim().isEmpty() ||
            txtEmail.getText().trim().isEmpty() ||
            txtDni.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Error: Existen Campos Vacios");
            return true;
        }
        return false;
    }

    private void guardar() {
        try {
            if (camposVacios()) return;

            Usuario u = new Usuario(0, txtNombre.getText().trim(), txtEmail.getText().trim(),
                    txtDni.getText().trim(), Integer.parseInt(txtPuntos.getText().trim()));

            if (usuarioDAO.existeUsuarioInsertar(u)) {
                JOptionPane.showMessageDialog(this, "Error: Usuario ya existe (duplicidad en Nombre, Email o DNI)");
                return;
            }

            boolean ok = usuarioDAO.insertar(u);
            JOptionPane.showMessageDialog(this, ok ? "Usuario guardado" : "No se pudo guardar");
            cargarTabla();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Puntos inválidos");
        }
    }

    private void actualizar() {
        try {
            if (camposVacios()) return;

            int id = Integer.parseInt(txtId.getText().trim());
            Usuario u = new Usuario(id, txtNombre.getText().trim(), txtEmail.getText().trim(),
                    txtDni.getText().trim(), Integer.parseInt(txtPuntos.getText().trim()));

            if (usuarioDAO.existeUsuarioActualizar(u)) {
                JOptionPane.showMessageDialog(this, "Error: Usuario ya existe (duplicidad en Nombre, Email o DNI)");
                return;
            }

            boolean ok = usuarioDAO.actualizar(u);
            JOptionPane.showMessageDialog(this, ok ? "Usuario actualizado" : "No se pudo actualizar");
            cargarTabla();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID/Puntos inválidos");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            boolean ok = usuarioDAO.eliminar(id);
            JOptionPane.showMessageDialog(this, ok ? "Usuario eliminado" : "No se pudo eliminar");
            cargarTabla();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        txtEmail.setText("");
        txtDni.setText("");
        txtPuntos.setText("0");
    }

    private void cargarTabla() {
        DefaultTableModel model = (DefaultTableModel) tblUsuarios.getModel();
        model.setRowCount(0);
        List<Usuario> lista = usuarioDAO.listar();
        for (Usuario u : lista) {
            model.addRow(new Object[]{u.getId(), u.getNombre(), u.getEmail(), u.getDni(), u.getPuntosAcumulados()});
        }
    }

    private void cargarSeleccion() {
        int row = tblUsuarios.getSelectedRow();
        if (row >= 0) {
            txtId.setText(String.valueOf(tblUsuarios.getValueAt(row, 0)));
            txtNombre.setText(String.valueOf(tblUsuarios.getValueAt(row, 1)));
            txtEmail.setText(String.valueOf(tblUsuarios.getValueAt(row, 2)));
            txtDni.setText(String.valueOf(tblUsuarios.getValueAt(row, 3)));
            txtPuntos.setText(String.valueOf(tblUsuarios.getValueAt(row, 4)));
        }
    }
}
