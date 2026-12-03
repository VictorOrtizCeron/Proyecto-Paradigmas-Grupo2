import java.time.LocalDate;
import java.util.Comparator;

/** Ordena por puntaje descendente y, en empate, por fecha ascendente. */
public class ComparadorPrioridad implements Comparator<Entrega> {
    private LocalDate hoy;

    public ComparadorPrioridad(LocalDate hoy) { this.hoy = hoy; }

    @Override
    public int compare(Entrega a, Entrega b) {
        int porPuntaje = Integer.compare(b.calcularPuntaje(hoy), a.calcularPuntaje(hoy));
        if (porPuntaje != 0) return porPuntaje;
        return a.getFechaProgramada().compareTo(b.getFechaProgramada());
    }
}
