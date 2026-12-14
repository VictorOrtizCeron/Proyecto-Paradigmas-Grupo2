import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;

public class Main {
    // Fecha simulada del sistema para que coincida con los datos de prueba del documento.
    public static final LocalDate HOY = LocalDate.of(2026, 11, 16);

    public static void main(String[] args) {
        GestorEntregas gestor = new GestorEntregas(HOY);
        // Los datos se guardan en la carpeta "datos", junto a donde se ejecuta el programa
        PersistenciaCSV archivo = new PersistenciaCSV(Paths.get("datos"));

        if (archivo.hayDatosGuardados()) {
            // Si ya hay datos de una ejecucion anterior, se cargan desde los archivos CSV
            try {
                archivo.cargar(gestor);
            } catch (IOException ex) {
                // No se abre el programa con datos incompletos ni se sobrescriben los archivos
                JOptionPane.showMessageDialog(null,
                        "No se pudieron leer los datos guardados.\n" + ex.getMessage()
                                + "\n\nRevise los archivos de la carpeta \"datos\" o eliminela para empezar con los datos de prueba.",
                        "Error al cargar los datos", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            // Primera vez: se cargan los datos de prueba y se guardan en los archivos CSV
            gestor.cargarDatosPrueba();
            try {
                archivo.guardar(gestor);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "No se pudieron crear los archivos de datos: " + ex.getMessage()
                                + "\nEl programa funcionara, pero los cambios no se guardaran.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        }

        SwingUtilities.invokeLater(() -> new VentanaPrincipal(gestor, archivo).setVisible(true));
    }
}
