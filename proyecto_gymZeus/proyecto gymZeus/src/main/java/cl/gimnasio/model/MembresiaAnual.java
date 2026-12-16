package cl.gimnasio.model;
import java.time.LocalDate;

public class MembresiaAnual extends Membresia {
    private final int descuentoRenovacion, sesionesEntrenador;
    public MembresiaAnual(String codigo, Cliente cliente, LocalDate inicio, LocalDate termino, int precioBase,
                          Estado estado, int descuentoRenovacion, int sesionesEntrenador) {
        super(codigo, cliente, inicio, termino, precioBase, estado);
        if (descuentoRenovacion <= 0 || descuentoRenovacion >= 100)
            throw new IllegalArgumentException("El descuento debe estar entre 1 y 99%.");
        if (sesionesEntrenador <= 0)
            throw new IllegalArgumentException("Las sesiones con entrenador deben ser mayores a cero.");
        this.descuentoRenovacion = descuentoRenovacion;
        this.sesionesEntrenador = sesionesEntrenador;
    }
    public int getDescuentoRenovacion() { return descuentoRenovacion; }
    public int getSesionesEntrenador() { return sesionesEntrenador; }
    @Override public String getTipo() { return "Anual"; }
    // C2: descuento variable, no fijo; redondeo al peso más cercano.
    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() * (100L - descuentoRenovacion) / 100.0;
        return Math.round(precio);
    }
    @Override public String mostrarBeneficios() {
        return sesionesEntrenador + " sesiones con entrenador; descuento de renovación de " + descuentoRenovacion + "%";
    }
}
