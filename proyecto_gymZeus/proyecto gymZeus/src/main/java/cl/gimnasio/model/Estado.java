package cl.gimnasio.model;

public final class Estado {
    public static final Estado ACTIVA = new Estado("ACTIVA");
    public static final Estado SUSPENDIDA = new Estado("SUSPENDIDA");
    public static final Estado VENCIDA = new Estado("VENCIDA");

    private final String nombre;

    private Estado(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static Estado desdeNombre(String nombre) {
        if ("ACTIVA".equals(nombre)) {
            return ACTIVA;
        }
        if ("SUSPENDIDA".equals(nombre)) {
            return SUSPENDIDA;
        }
        if ("VENCIDA".equals(nombre)) {
            return VENCIDA;
        }
        throw new IllegalArgumentException("Estado inválido: " + nombre);
    }

    public Estado siguiente() {
        if (this == ACTIVA) {
            return SUSPENDIDA;
        }
        if (this == SUSPENDIDA) {
            return VENCIDA;
        }
        throw new IllegalStateException("La membresía ya está VENCIDA.");
    }

    @Override
    public String toString() {
        return nombre;
    }
}
