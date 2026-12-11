import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.*;

public class VentanaContactos extends JFrame implements ActionListener {

    private JTextField txtNombre;
    private JTextField txtNumero;
    private JButton btnCreate;
    private JButton btnRead;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JTextArea areaSalida;
    private GestorContactos gestor;

    public VentanaContactos() {
        gestor = new GestorContactos("friendsContact.txt");

        setTitle("Gestión de Contactos");
        setSize(480, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 10, 10));
        panelCampos.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelCampos.add(txtNombre);

        panelCampos.add(new JLabel("Número:"));
        txtNumero = new JTextField();
        panelCampos.add(txtNumero);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        btnCreate = new JButton("Create");
        btnRead = new JButton("Read");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");

        btnCreate.addActionListener(this);
        btnRead.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);

        panelBotones.add(btnCreate);
        panelBotones.add(btnRead);
        panelBotones.add(btnUpdate);
        panelBotones.add(btnDelete);
        panelBotones.add(btnClear);

     
        areaSalida = new JTextArea(10, 35);
        areaSalida.setEditable(false);
        areaSalida.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(areaSalida);

        JPanel panelNorte = new JPanel(new BorderLayout(5, 10));
        panelNorte.add(panelCampos, BorderLayout.NORTH);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        panelPrincipal.add(panelNorte, BorderLayout.NORTH);
        panelPrincipal.add(scrollPane, BorderLayout.CENTER);

        add(panelPrincipal);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String nombre = txtNombre.getText().trim();
        String numeroTexto = txtNumero.getText().trim();

        try {
            if (e.getSource() == btnCreate) {
                if (nombre.isEmpty() || numeroTexto.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ingrese nombre y número.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                long numero = Long.parseLong(numeroTexto);
                String mensaje = gestor.crearContacto(nombre, numero);
                JOptionPane.showMessageDialog(this, mensaje);
                areaSalida.setText(gestor.leerContactos(""));

            } else if (e.getSource() == btnRead) {
                // Si el campo nombre está vacío, muestra todos los contactos
                String resultado = gestor.leerContactos(nombre);
                areaSalida.setText(resultado);

            } else if (e.getSource() == btnUpdate) {
                if (nombre.isEmpty() || numeroTexto.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ingrese el nombre a actualizar y el nuevo número.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                long nuevoNumero = Long.parseLong(numeroTexto);
                String mensaje = gestor.actualizarContacto(nombre, nuevoNumero);
                JOptionPane.showMessageDialog(this, mensaje);
                areaSalida.setText(gestor.leerContactos(""));

            } else if (e.getSource() == btnDelete) {
                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ingrese el nombre del contacto a eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String mensaje = gestor.eliminarContacto(nombre);
                JOptionPane.showMessageDialog(this, mensaje);
                areaSalida.setText(gestor.leerContactos(""));

            } else if (e.getSource() == btnClear) {
                txtNombre.setText("");
                txtNumero.setText("");
                areaSalida.setText("");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El campo Número debe contener solo dígitos válidos.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error de entrada/salida con el archivo: " + ex.getMessage(), "Error de archivo", JOptionPane.ERROR_MESSAGE);
        }
    }
}