public enum Prioridad {
    ALTA(3), MEDIA(2), BAJA(1);

    private final int peso;

    Prioridad(int peso) { this.peso = peso; }

    public int getPeso() { return peso; }
}
