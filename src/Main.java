import javax.swing.SwingUtilities;
import java.time.LocalDate;

public class Main {
    // Fecha simulada del sistema para que coincida con los datos de prueba del documento.
    public static final LocalDate HOY = LocalDate.of(2026, 11, 16);

    public static void main(String[] args) {
        GestorEntregas gestor = new GestorEntregas(HOY);
        gestor.cargarDatosPrueba();
        SwingUtilities.invokeLater(() -> new VentanaPrincipal(gestor).setVisible(true));
    }
}
