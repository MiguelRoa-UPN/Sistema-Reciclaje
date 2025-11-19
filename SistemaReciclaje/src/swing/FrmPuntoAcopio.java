package swing;


import dao.PuntoAcopioDAO;
import modelo.PuntoAcopio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class FrmPuntoAcopio extends JPanel {
    private JTextField txtId, txtNombre, txtDireccion, txtDistrito;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar, btnCargar;
    private JTable tbl;
    private PuntoAcopioDAO dao = new PuntoAcopioDAO();

    public FrmPuntoAcopio() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Punto de Acopio"));

        // ID automático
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
                if (Character.isISOControl(c)) return; // permitir borrar
                if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
                    e.consume();
                    JOptionPane.showMessageDialog(null, "Solo se permiten letras en el nombre");
                }
            }
        });
        form.add(txtNombre);

        // Dirección
        form.add(new JLabel("Dirección:"));
        txtDireccion = new JTextField();
        form.add(txtDireccion);

        // Distrito (solo letras)
        form.add(new JLabel("Distrito:"));
        txtDistrito = new JTextField();
        txtDistrito.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isISOControl(c)) return;
                if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
                    e.consume();
                    JOptionPane.showMessageDialog(null, "Solo se permiten letras en el distrito");
                }
            }
        });
        form.add(txtDistrito);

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
        tbl = new JTable(new DefaultTableModel(new Object[]{"ID","Nombre","Dirección","Distrito"},0));
        add(new JScrollPane(tbl), BorderLayout.SOUTH);

        // Eventos
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnCargar.addActionListener(e -> cargarTabla());
        tbl.getSelectionModel().addListSelectionListener(e -> cargarSeleccion());
    }

    // Validación de campos vacíos
    private boolean camposVacios() {
        if (txtNombre.getText().trim().isEmpty() ||
            txtDireccion.getText().trim().isEmpty() ||
            txtDistrito.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Error: Campo vacío. Completa Nombre, Dirección y Distrito");
            return true;
        }
        return false;
    }

    private void guardar() {
        if (camposVacios()) return;

        PuntoAcopio p = new PuntoAcopio(0, txtNombre.getText().trim(),
                txtDireccion.getText().trim(), txtDistrito.getText().trim());

        if (dao.existePuntoInsertar(p)) {
            JOptionPane.showMessageDialog(this, "Error: Punto de acopio ya existe");
            return;
        }

        boolean ok = dao.insertar(p);
        JOptionPane.showMessageDialog(this, ok ? "Guardado" : "No se pudo guardar");
        cargarTabla();
        limpiar();
    }

    private void actualizar() {
        if (camposVacios()) return;

        try {
            int id = Integer.parseInt(txtId.getText().trim());
            PuntoAcopio p = new PuntoAcopio(id, txtNombre.getText().trim(),
                    txtDireccion.getText().trim(), txtDistrito.getText().trim());

            if (dao.existePuntoActualizar(p)) {
                JOptionPane.showMessageDialog(this, "Error: Punto de acopio ya existe");
                return;
            }

            boolean ok = dao.actualizar(p);
            JOptionPane.showMessageDialog(this, ok ? "Actualizado" : "No se pudo actualizar");
            cargarTabla();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            boolean ok = dao.eliminar(id);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Punto de acopio eliminado");
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se puede eliminar: el punto de acopio está asociado a registros de reciclaje");
            }
            cargarTabla();
            limpiar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        txtDireccion.setText("");
        txtDistrito.setText("");
    }

    private void cargarTabla() {
        DefaultTableModel m = (DefaultTableModel) tbl.getModel();
        m.setRowCount(0);
        List<PuntoAcopio> lista = dao.listar();
        for (PuntoAcopio p : lista) {
            m.addRow(new Object[]{p.getId(), p.getNombre(), p.getDireccion(), p.getDistrito()});
        }
    }

    private void cargarSeleccion() {
        int row = tbl.getSelectedRow();
        if (row >= 0) {
            txtId.setText(String.valueOf(tbl.getValueAt(row,0)));
            txtNombre.setText(String.valueOf(tbl.getValueAt(row,1)));
            txtDireccion.setText(String.valueOf(tbl.getValueAt(row,2)));
            txtDistrito.setText(String.valueOf(tbl.getValueAt(row,3)));
        }
    }
}
