import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ResumenDiario {
    private LocalDate fecha;
    private int total;
    private int pendientes;
    private int enRuta;
    private int entregadas;
    private int canceladas;
    private List<Entrega> atrasadas = new ArrayList<>();
    private Map<String, Integer> cargaPorResponsable = new LinkedHashMap<>();

    public ResumenDiario(LocalDate fecha, List<Entrega> todas, LocalDate hoy) {
        this.fecha = fecha;
        for (Entrega e : todas) {
            if (e.estaAtrasada(hoy)) atrasadas.add(e);
            if (!e.getFechaProgramada().equals(fecha)) continue;
            total++;
            switch (e.getEstado()) {
                case PENDIENTE: pendientes++; break;
                case EN_RUTA: enRuta++; break;
                case ENTREGADA: entregadas++; break;
                case CANCELADA: canceladas++; break;
            }
            String quien = e.getResponsable() == null ? "Sin asignar" : e.getResponsable().getNombre();
            cargaPorResponsable.merge(quien, 1, Integer::sum);
        }
    }

    public double porcentajeAvance() {
        return total == 0 ? 0 : entregadas * 100.0 / total;
    }

    public LocalDate getFecha() { return fecha; }
    public int getTotal() { return total; }
    public int getPendientes() { return pendientes; }
    public int getEnRuta() { return enRuta; }
    public int getEntregadas() { return entregadas; }
    public int getCanceladas() { return canceladas; }
    public List<Entrega> getAtrasadas() { return atrasadas; }
    public Map<String, Integer> getCargaPorResponsable() { return cargaPorResponsable; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Resumen del ").append(Formato.fecha(fecha)).append("\n\n");
        sb.append("Total: ").append(total).append("\n");
        sb.append("Pendientes: ").append(pendientes).append("\n");
        sb.append("En ruta: ").append(enRuta).append("\n");
        sb.append("Entregadas: ").append(entregadas).append("\n");
        sb.append("Canceladas: ").append(canceladas).append("\n");
        sb.append(String.format("Avance: %.0f %%%n%n", porcentajeAvance()));
        sb.append("Carga por responsable:\n");
        cargaPorResponsable.forEach((k, v) -> sb.append("  ").append(k).append(": ").append(v).append("\n"));
        sb.append("\nAtrasadas:\n");
        if (atrasadas.isEmpty()) sb.append("  (ninguna)\n");
        for (Entrega e : atrasadas) {
            sb.append("  ").append(e.getId()).append(" - ").append(e.getCliente())
              .append(" (").append(Formato.fecha(e.getFechaProgramada())).append(")\n");
        }
        return sb.toString();
    }
}
