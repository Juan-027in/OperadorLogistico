import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class Logistica extends JFrame {

    private ArrayList<Envio> envios = new ArrayList<>();
    private DefaultTableModel modeloTabla;
    private JTable tabla;

    private JTextField txtNumero, txtCliente, txtPeso, txtDistancia;
    private JComboBox<String> cbTipo;

    public Logistica() {
        setTitle("Operador Logístico");
        setSize(680, 460);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        panelForm.add(new JLabel("Número"), g);
        g.gridx = 1; g.weightx = 0.4;
        txtNumero = new JTextField(10);
        panelForm.add(txtNumero, g);
        g.gridx = 2; g.weightx = 0;
        panelForm.add(new JLabel("Tipo"), g);
        g.gridx = 3; g.weightx = 0.4;
        cbTipo = new JComboBox<>(new String[]{"Terrestre", "Aéreo", "Marítimo"});
        panelForm.add(cbTipo, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        panelForm.add(new JLabel("Cliente"), g);
        g.gridx = 1; g.weightx = 0.4;
        txtCliente = new JTextField(10);
        panelForm.add(txtCliente, g);
        g.gridx = 2; g.weightx = 0;
        panelForm.add(new JLabel("Distancia en Km"), g);
        g.gridx = 3; g.weightx = 0.4;
        txtDistancia = new JTextField(10);
        panelForm.add(txtDistancia, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        panelForm.add(new JLabel("Peso"), g);
        g.gridx = 1; g.weightx = 0.4;
        txtPeso = new JTextField(10);
        panelForm.add(txtPeso, g);
        g.gridx = 2; g.weightx = 0;
        JButton btnGuardar = new JButton("Guardar");
        panelForm.add(btnGuardar, g);
        g.gridx = 3;
        JButton btnCancelar = new JButton("Cancelar");
        panelForm.add(btnCancelar, g);

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        JButton btnAgregar = new JButton("+ Agregar envío");
        JButton btnRetirar = new JButton("- Retirar envío");
        toolBar.add(btnAgregar);
        toolBar.addSeparator();
        toolBar.add(btnRetirar);

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(toolBar, BorderLayout.NORTH);
        panelSuperior.add(panelForm, BorderLayout.CENTER);

        modeloTabla = new DefaultTableModel(
            new String[]{"Tipo", "Código", "Cliente", "Peso", "Distancia", "Costo"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tabla);

        add(panelSuperior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> guardarEnvio());
        btnCancelar.addActionListener(e -> limpiar());
        btnAgregar.addActionListener(e -> limpiar());
        btnRetirar.addActionListener(e -> retirarEnvio());

        setVisible(true);
    }

    private void guardarEnvio() {
        try {
            String codigo    = txtNumero.getText().trim();
            String cliente   = txtCliente.getText().trim();
            double peso      = Double.parseDouble(txtPeso.getText().trim());
            double distancia = Double.parseDouble(txtDistancia.getText().trim());
            String tipo      = (String) cbTipo.getSelectedItem();

            if (codigo.isEmpty() || cliente.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos.");
                return;
            }

            Envio envio;
            switch (tipo) {
                case "Terrestre": envio = new Terrestre(codigo, cliente, peso, distancia); break;
                case "Aéreo":     envio = new Aereo(codigo, cliente, peso, distancia);     break;
                default:          envio = new Maritimo(codigo, cliente, peso, distancia);  break;
            }

            envios.add(envio);
            modeloTabla.addRow(new Object[]{
                tipo, codigo, cliente, peso, distancia, envio.calcularTarifa()
            });
            limpiar();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Peso y Distancia deben ser valores numéricos.");
        }
    }

    private void retirarEnvio() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un envío en la tabla para retirar.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Retirar el envío seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            envios.remove(fila);
            modeloTabla.removeRow(fila);
        }
    }

    private void limpiar() {
        txtNumero.setText("");
        txtCliente.setText("");
        txtPeso.setText("");
        txtDistancia.setText("");
        cbTipo.setSelectedIndex(0);
        txtNumero.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Logistica::new);
    }
}
