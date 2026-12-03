public enum EstadoEntrega {
    PENDIENTE, EN_RUTA, ENTREGADA, CANCELADA;

    public boolean puedeCambiarA(EstadoEntrega nuevo) {
        switch (this) {
            case PENDIENTE: return nuevo == EN_RUTA || nuevo == CANCELADA;
            case EN_RUTA:   return nuevo == ENTREGADA || nuevo == PENDIENTE || nuevo == CANCELADA;
            default:        return false; // ENTREGADA y CANCELADA son finales
        }
    }

    public boolean estaCerrada() {
        return this == ENTREGADA || this == CANCELADA;
    }
}
