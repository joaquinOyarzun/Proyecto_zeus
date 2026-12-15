package cl.gimnasio.model;
import java.time.LocalDate;

public class MembresiaAnual extends Membresia {
    private final int descuentoRenovacion, sesionesEntrenador;
    public MembresiaAnual(String codigo, Cliente cliente, LocalDate inicio, LocalDate termino, int precioBase,
                          Estado estado, int descuentoRenovacion, int sesionesEntrenador) {
        super(codigo, cliente, inicio, termino, precioBase, estado);
        if (descuentoRenovacion <= 0 || descuentoRenovacion >= 100 || sesionesEntrenador <= 0)
            throw new IllegalArgumentException("Descuento entre 1 y 99%; sesiones mayores a cero.");
        this.descuentoRenovacion = descuentoRenovacion; this.sesionesEntrenador = sesionesEntrenador;
    }
    public int getDescuentoRenovacion() { return descuentoRenovacion; }
    public int getSesionesEntrenador() { return sesionesEntrenador; }
    @Override public String getTipo() { return "Anual"; }
    // C2: descuento variable, no fijo; redondeo al peso más cercano.
    @Override public double calcularPrecioFinal() { return Math.round(getPrecioBase() * (100L-descuentoRenovacion) / 100.0); }
    @Override public String mostrarBeneficios() {
        return sesionesEntrenador + " sesiones con entrenador; descuento de renovación de " + descuentoRenovacion + "%";
    }
}
