
package cl.gimnasio.model;

import java.time.LocalDate;

public class MembresiaMensual extends Membresia {

    private final int meses;
    private final int cantidadClases;
    private final int diasCongelacion;

    public MembresiaMensual(String codigo, Cliente cliente,
                            LocalDate inicio, LocalDate termino,
                            int precioBase, Estado estado,
                            int meses, int cantidadClases,
                            int diasCongelacion) {

        super(codigo, cliente, inicio, termino, precioBase, estado);

        // Validar los datos de la membresía mensual.
        if (meses <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de meses debe ser mayor a cero.");
        }

        if (cantidadClases <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de clases debe ser mayor a cero.");
        }

        if (diasCongelacion <= 0) {
            throw new IllegalArgumentException(
                    "Los días de congelación deben ser mayores a cero.");
        }

        this.meses = meses;
        this.cantidadClases = cantidadClases;
        this.diasCongelacion = diasCongelacion;
    }

    public int getMeses() {
        return meses;
    }

    public int getCantidadClases() {
        return cantidadClases;
    }

    public int getDiasCongelacion() {
        return diasCongelacion;
    }

    @Override
    public String getTipo() {
        return "Mensual";
    }

    @Override
    public double calcularPrecioFinal() {
        return Math.round((double) getPrecioBase() * meses);
    }

    @Override
    public String mostrarBeneficios() {
        return cantidadClases + " clases; "
                + (getEstado() == Estado.ACTIVA
                ? diasCongelacion + " días de congelación permitidos"
                : "congelación no disponible en este estado");
    }
}
