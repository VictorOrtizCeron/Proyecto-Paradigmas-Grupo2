import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Entrega {
    private String id;
    private String cliente;
    private String direccion;
    private String descripcion;
    private LocalDate fechaProgramada;
    private Prioridad prioridad;
    private EstadoEntrega estado;
    private Colaborador responsable;

    public Entrega(String id, String cliente, String direccion, String descripcion,
                   LocalDate fechaProgramada, Prioridad prioridad) {
        this.id = id;
        this.cliente = cliente;
        this.direccion = direccion;
        this.descripcion = descripcion;
        this.fechaProgramada = fechaProgramada;
        this.prioridad = prioridad;
        this.estado = EstadoEntrega.PENDIENTE;
    }

    /** Puntaje = peso de prioridad + urgencia (hoy o atrasada: 3, mañana: 2, después: 1). */
    public int calcularPuntaje(LocalDate hoy) {
        long dias = ChronoUnit.DAYS.between(hoy, fechaProgramada);
        int urgencia = dias <= 0 ? 3 : (dias == 1 ? 2 : 1);
        return prioridad.getPeso() + urgencia;
    }

    public boolean estaAtrasada(LocalDate hoy) {
        return !estado.estaCerrada() && fechaProgramada.isBefore(hoy);
    }

    public void cambiarEstado(EstadoEntrega nuevo) {
        if (!estado.puedeCambiarA(nuevo)) {
            throw new ValidacionException("Cambio de estado no permitido");
        }
        if (nuevo == EstadoEntrega.EN_RUTA && responsable == null) {
            throw new ValidacionException("Asigne un responsable antes de despachar");
        }
        estado = nuevo;
    }

    public void asignar(Colaborador c) { this.responsable = c; }

    public String getId() { return id; }
    public String getCliente() { return cliente; }
    public String getDireccion() { return direccion; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFechaProgramada() { return fechaProgramada; }
    public Prioridad getPrioridad() { return prioridad; }
    public EstadoEntrega getEstado() { return estado; }
    public Colaborador getResponsable() { return responsable; }

    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setFechaProgramada(LocalDate fecha) { this.fechaProgramada = fecha; }
    public void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }
    /** Solo para cargar datos de prueba con un estado inicial. */
    void setEstadoInicial(EstadoEntrega estado) { this.estado = estado; }
}
