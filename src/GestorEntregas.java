import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestorEntregas {
    private List<Entrega> entregas = new ArrayList<>();
    private List<Colaborador> colaboradores = new ArrayList<>();
    private int consecutivo = 0;
    private LocalDate hoy; // fecha de referencia del sistema

    public GestorEntregas(LocalDate hoy) { this.hoy = hoy; }

    public Entrega registrarEntrega(String cliente, String direccion, LocalDate fecha, Prioridad p) {
        return registrarEntrega(cliente, direccion, "", fecha, p);
    }

    public Entrega registrarEntrega(String cliente, String direccion, String descripcion, LocalDate fecha, Prioridad p) {
        if (cliente == null || cliente.isBlank() || direccion == null || direccion.isBlank()) {
            throw new ValidacionException("Cliente y dirección son obligatorios");
        }
        if (fecha == null || fecha.isBefore(hoy)) {
            throw new ValidacionException("La fecha debe ser hoy o posterior");
        }
        if (p == null) throw new ValidacionException("Seleccione una prioridad");
        consecutivo++;
        Entrega e = new Entrega(String.format("E%02d", consecutivo), cliente.trim(), direccion.trim(),
                descripcion == null ? "" : descripcion.trim(), fecha, p);
        entregas.add(e);
        return e;
    }

    public void cambiarPrioridad(String id, Prioridad p) {
        Entrega e = buscarAbierta(id);
        if (p == null) throw new ValidacionException("Seleccione una prioridad");
        e.setPrioridad(p);
    }

    public void reprogramar(String id, LocalDate fecha) {
        Entrega e = buscarAbierta(id);
        if (fecha == null || fecha.isBefore(hoy)) {
            throw new ValidacionException("La fecha debe ser hoy o posterior");
        }
        // Si la entrega ya tiene responsable y se mueve a otro dia, se revisa
        // que esa persona todavia tenga espacio en la nueva fecha.
        // Se usa la misma regla de capacidad que al asignar un responsable.
        Colaborador responsable = e.getResponsable();
        if (responsable != null && !fecha.equals(e.getFechaProgramada())) {
            int cargaNuevaFecha = cargaDe(responsable, fecha);
            if (!responsable.tieneCapacidad(cargaNuevaFecha)) {
                throw new ValidacionException("El responsable no tiene espacio en la nueva fecha");
            }
        }
        e.setFechaProgramada(fecha);
    }

    /** Asigna al colaborador con menor carga en la fecha de la entrega. */
    public Colaborador asignarResponsable(String id) {
        Entrega e = buscarAbierta(id);
        Colaborador mejor = null;
        int menorCarga = Integer.MAX_VALUE;
        for (Colaborador c : colaboradores) {
            int carga = cargaDe(c, e.getFechaProgramada());
            if (c.tieneCapacidad(carga) && carga < menorCarga) {
                mejor = c;
                menorCarga = carga;
            }
        }
        if (mejor == null) throw new ValidacionException("No hay colaboradores disponibles");
        e.asignar(mejor);
        return mejor;
    }

    public void cambiarEstado(String id, EstadoEntrega nuevo) {
        buscar(id).cambiarEstado(nuevo);
    }

    /** Pendientes y en ruta, ordenadas por puntaje y luego por fecha. */
    public List<Entrega> listarOrdenadas(LocalDate hoy) {
        List<Entrega> lista = new ArrayList<>();
        for (Entrega e : entregas) {
            if (!e.getEstado().estaCerrada()) lista.add(e);
        }
        lista.sort(new ComparadorPrioridad(hoy));
        return lista;
    }

    public List<Entrega> filtrarPorEstado(EstadoEntrega estado) {
        List<Entrega> lista = new ArrayList<>();
        for (Entrega e : entregas) {
            if (estado == null || e.getEstado() == estado) lista.add(e);
        }
        return lista;
    }

    public ResumenDiario generarResumen(LocalDate fecha) {
        return new ResumenDiario(fecha, entregas, hoy);
    }


    /** Consulta individual de una entrega. */
    public Entrega consultar(String id) { return buscar(id); }

    private Entrega buscar(String id) {
        for (Entrega e : entregas) {
            if (e.getId().equalsIgnoreCase(id)) return e;
        }
        throw new ValidacionException("No existe la entrega " + id);
    }

    private Entrega buscarAbierta(String id) {
        Entrega e = buscar(id);
        if (e.getEstado().estaCerrada()) {
            throw new ValidacionException("La entrega " + id + " ya está cerrada");
        }
        return e;
    }

    private int cargaDe(Colaborador c, LocalDate fecha) {
        int carga = 0;
        for (Entrega e : entregas) {
            if (e.getResponsable() == c && e.getFechaProgramada().equals(fecha)
                    && e.getEstado() != EstadoEntrega.CANCELADA) {
                carga++;
            }
        }
        return carga;
    }

    // ---- Datos de prueba ----

    public void agregarColaborador(Colaborador c) { colaboradores.add(c); }

    /**
     * Agrega una entrega leida del archivo CSV, sin volver a validar su fecha
     * (puede ser una entrega antigua). Tambien ajusta el consecutivo para que
     * las nuevas entregas sigan la numeracion y no repitan un id.
     */
    void agregarEntregaGuardada(Entrega e) {
        entregas.add(e);
        int numero = Integer.parseInt(e.getId().substring(1));
        if (numero > consecutivo) consecutivo = numero;
    }

    public List<Entrega> getEntregas() { return entregas; }
    public List<Colaborador> getColaboradores() { return colaboradores; }
    public LocalDate getHoy() { return hoy; }


    /** Carga los datos iniciales del documento (sin validar fechas, porque son históricos). */
    public void cargarDatosPrueba() {
        Colaborador c01 = new Colaborador("C01", "Ana Mora", 3);
        Colaborador c02 = new Colaborador("C02", "Luis Vargas", 2);
        Colaborador c03 = new Colaborador("C03", "Sofía Jiménez", 2);
        colaboradores.add(c01);
        colaboradores.add(c02);
        colaboradores.add(c03);

        cargar("Farmacia La Paz", "Heredia centro", "16/11/2026", Prioridad.ALTA, EstadoEntrega.PENDIENTE, null);
        cargar("Panadería Sol", "San Pedro", "16/11/2026", Prioridad.MEDIA, EstadoEntrega.PENDIENTE, c01);
        cargar("Ferretería El Clavo", "Tibás", "17/11/2026", Prioridad.BAJA, EstadoEntrega.PENDIENTE, null);
        cargar("Soda Doña Rosa", "Moravia", "15/11/2026", Prioridad.MEDIA, EstadoEntrega.PENDIENTE, null);
        cargar("Librería Atenas", "Escazú", "18/11/2026", Prioridad.ALTA, EstadoEntrega.PENDIENTE, null);
        cargar("Óptica Visión", "Curridabat", "16/11/2026", Prioridad.BAJA, EstadoEntrega.EN_RUTA, c02);
        cargar("Veterinaria Patitas", "Santa Ana", "20/11/2026", Prioridad.MEDIA, EstadoEntrega.PENDIENTE, null);
        cargar("Super Lucía", "Alajuela", "16/11/2026", Prioridad.ALTA, EstadoEntrega.ENTREGADA, c01);
        cargar("Café Montaña", "Coronado", "19/11/2026", Prioridad.BAJA, EstadoEntrega.CANCELADA, null);
        cargar("Taller Rápido", "Guadalupe", "16/11/2026", Prioridad.MEDIA, EstadoEntrega.PENDIENTE, null);
    }

    private void cargar(String cliente, String dir, String fecha, Prioridad p, EstadoEntrega est, Colaborador resp) {
        consecutivo++;
        Entrega e = new Entrega(String.format("E%02d", consecutivo), cliente, dir, "", Formato.leerFecha(fecha), p);
        e.asignar(resp);
        e.setEstadoInicial(est);
        entregas.add(e);
    }
}
