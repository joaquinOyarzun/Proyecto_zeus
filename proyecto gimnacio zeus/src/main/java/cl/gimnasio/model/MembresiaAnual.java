
package cl.gimnasio.model;

import java.time.LocalDate;

public class MembresiaAnual extends Membresia {

    private final int descuentoRenovacion;
    private final int sesionesEntrenador;

    public MembresiaAnual(String codigo, Cliente cliente,
                          LocalDate inicio, LocalDate termino,
                          int precioBase, Estado estado,
                          int descuentoRenovacion,
                          int sesionesEntrenador) {

        super(codigo, cliente, inicio, termino, precioBase, estado);

        // Validar los datos de la membresía anual.
        if (descuentoRenovacion <= 0 || descuentoRenovacion >= 100) {
            throw new IllegalArgumentException(
                    "El descuento debe estar entre 1 y 99%.");
        }

        if (sesionesEntrenador <= 0) {
            throw new IllegalArgumentException(
                    "Las sesiones con entrenador deben ser mayores a cero.");
        }

        this.descuentoRenovacion = descuentoRenovacion;
        this.sesionesEntrenador = sesionesEntrenador;
    }

    public int getDescuentoRenovacion() {
        return descuentoRenovacion;
    }

    public int getSesionesEntrenador() {
        return sesionesEntrenador;
    }

    @Override
    public String getTipo() {
        return "Anual";
    }

    @Override
    public double calcularPrecioFinal() {
        return Math.round(getPrecioBase()
                * (100L - descuentoRenovacion) / 100.0);
    }

    @Override
    public String mostrarBeneficios() {
        return sesionesEntrenador + " sesiones con entrenador; "
                + "descuento de renovación de "
                + descuentoRenovacion + "%";
    }
}

