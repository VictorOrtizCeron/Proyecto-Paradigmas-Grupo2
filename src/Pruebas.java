import java.time.LocalDate;

/** Casos de prueba P1–P11 por consola (sin interfaz gráfica). */
public class Pruebas {
    static GestorEntregas nuevo() {
        GestorEntregas g = new GestorEntregas(Main.HOY);
        g.cargarDatosPrueba();
        return g;
    }

    static void caso(String nombre, Runnable r) {
        try {
            r.run();
        } catch (ValidacionException ex) {
            System.out.println(nombre + " -> ValidacionException: \"" + ex.getMessage() + "\"");
        }
    }

    public static void main(String[] args) {
        caso("P1", () -> {
            Entrega e = nuevo().registrarEntrega("Bazar Lin", "Zapote", LocalDate.of(2026, 11, 17), Prioridad.ALTA);
            System.out.println("P1 -> " + e.getId() + " " + e.getEstado() + " responsable=" + e.getResponsable());
        });
        caso("P2", () -> {
            StringBuilder sb = new StringBuilder("P2 -> ");
            for (Entrega e : nuevo().listarOrdenadas(Main.HOY)) {
                sb.append(e.getId()).append("(").append(e.calcularPuntaje(Main.HOY)).append(") ");
            }
            System.out.println(sb);
        });
        caso("P3", () -> System.out.println("P3 -> " + nuevo().asignarResponsable("E01")));
        caso("P4", () -> {
            GestorEntregas g = nuevo();
            g.cambiarEstado("E02", EstadoEntrega.EN_RUTA);
            System.out.println("P4 -> E02 " + g.consultar("E02").getEstado());
        });
        caso("P5", () -> System.out.println("P5 -> " + nuevo().generarResumen(Main.HOY)));
        caso("P6", () -> nuevo().registrarEntrega("", "Zapote", Main.HOY, Prioridad.ALTA));
        caso("P7", () -> nuevo().registrarEntrega("Bazar Lin", "Zapote", LocalDate.of(2026, 11, 10), Prioridad.ALTA));
        caso("P8", () -> Formato.leerFecha("31/02/2026"));
        caso("P9", () -> {
            GestorEntregas g = nuevo();
            g.asignarResponsable("E01"); // C03 (1/2)
            g.asignarResponsable("E10"); // C02 (2/2)
            g.registrarEntrega("Extra 1", "X", Main.HOY, Prioridad.BAJA);
            g.asignarResponsable("E11"); // C01 (3/3)
            g.registrarEntrega("Extra 2", "X", Main.HOY, Prioridad.BAJA);
            g.asignarResponsable("E12"); // C03 (2/2)
            g.registrarEntrega("Extra 3", "X", Main.HOY, Prioridad.BAJA);
            g.asignarResponsable("E13"); // todos llenos
        });
        caso("P10", () -> nuevo().cambiarEstado("E08", EstadoEntrega.PENDIENTE));
        caso("P11", () -> nuevo().cambiarEstado("E10", EstadoEntrega.EN_RUTA));
    }
}
