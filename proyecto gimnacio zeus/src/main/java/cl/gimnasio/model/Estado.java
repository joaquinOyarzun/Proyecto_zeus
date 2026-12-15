package cl.gimnasio.model;

public enum Estado {
    ACTIVA, SUSPENDIDA, VENCIDA;

    public Estado siguiente() {
        return switch (this) {
            case ACTIVA -> SUSPENDIDA;
            case SUSPENDIDA -> VENCIDA;
            case VENCIDA -> throw new IllegalStateException("La membresía ya está VENCIDA.");
        };
    }
}
