public class Colaborador {
    private String id;
    private String nombre;
    private int capacidadDiaria;

    public Colaborador(String id, String nombre, int capacidadDiaria) {
        this.id = id;
        this.nombre = nombre;
        this.capacidadDiaria = capacidadDiaria;
    }

    public boolean tieneCapacidad(int cargaActual) { return cargaActual < capacidadDiaria; }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public int getCapacidadDiaria() { return capacidadDiaria; }

    @Override
    public String toString() { return id + " - " + nombre; }
}
