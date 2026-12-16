package cl.gimnasio.model;

import java.time.LocalDate;

public abstract class Membresia implements Beneficiable {
    private final String codigo;
    private final Cliente cliente;
    private final LocalDate fechaInicio, fechaTermino;
    private final int precioBase;
    private final Estado estado;

    protected Membresia(String codigo, Cliente cliente, LocalDate inicio, LocalDate termino, int precioBase, Estado estado) {
        if (codigo == null || !codigo.matches("MEM-[0-9]{4}") || codigo.equals("MEM-0000"))
            throw new IllegalArgumentException("Código inválido: use MEM-0001 a MEM-9999.");
        if (cliente == null) throw new IllegalArgumentException("Seleccione un cliente.");
        if (inicio == null || termino == null || termino.isBefore(inicio))
            throw new IllegalArgumentException("El término no puede ser anterior al inicio; ambas fechas son obligatorias.");
        // MySQL DATE admite años entre 1000 y 9999.
        if (inicio.getYear() < 1000 || termino.getYear() > 9999)
            throw new IllegalArgumentException("Las fechas deben estar entre los años 1000 y 9999.");
        if (precioBase <= 0) throw new IllegalArgumentException("El precio base debe ser mayor a cero.");
        if (estado == null) throw new IllegalArgumentException("El estado es obligatorio.");
        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaInicio = inicio;
        this.fechaTermino = termino;
        this.precioBase = precioBase;
        this.estado = estado;
    }
    public String getCodigo() { return codigo; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaTermino() { return fechaTermino; }
    public int getPrecioBase() { return precioBase; }
    public Estado getEstado() { return estado; }
    public abstract String getTipo();
    public abstract double calcularPrecioFinal();

    // R1: solo se permite el siguiente estado, con fecha de término inclusiva.
    public Estado siguienteEstado() { return siguienteEstado(LocalDate.now()); }
    public Estado siguienteEstado(LocalDate hoy) {
        Estado siguiente = estado.siguiente();
        if (siguiente == Estado.VENCIDA && !hoy.isAfter(fechaTermino))
            throw new IllegalStateException("Solo puede vencer después de la fecha de término.");
        return siguiente;
    }
    public void verificarEditable() {
        if (estado == Estado.VENCIDA)
            throw new IllegalStateException("No se puede editar ni eliminar una membresía VENCIDA.");
    }
}
