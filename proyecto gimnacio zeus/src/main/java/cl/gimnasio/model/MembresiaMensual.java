package cl.gimnasio.model;
import java.time.LocalDate;

public class MembresiaMensual extends Membresia {
    private final int meses, cantidadClases, diasCongelacion;
    public MembresiaMensual(String codigo, Cliente cliente, LocalDate inicio, LocalDate termino, int precioBase,
                            Estado estado, int meses, int cantidadClases, int diasCongelacion) {
        super(codigo, cliente, inicio, termino, precioBase, estado);
        if (meses <= 0 || cantidadClases <= 0 || diasCongelacion <= 0)
            throw new IllegalArgumentException("Meses, clases y días de congelación deben ser positivos.");
        this.meses = meses; this.cantidadClases = cantidadClases; this.diasCongelacion = diasCongelacion;
    }
    public int getMeses() { return meses; }
    public int getCantidadClases() { return cantidadClases; }
    public int getDiasCongelacion() { return diasCongelacion; }
    @Override public String getTipo() { return "Mensual"; }
    // C2: meses es un dato propio, el precio base es mensual.
    @Override public double calcularPrecioFinal() { return Math.round((double)getPrecioBase() * meses); }
    @Override public String mostrarBeneficios() {
        return cantidadClases + " clases; " + (getEstado() == Estado.ACTIVA
                ? diasCongelacion + " días de congelación permitidos" : "congelación no disponible en este estado");
    }
}
