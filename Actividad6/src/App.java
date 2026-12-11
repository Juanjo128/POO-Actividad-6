import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaContactos ventana = new VentanaContactos();
            ventana.setVisible(true);
        });
    }
}