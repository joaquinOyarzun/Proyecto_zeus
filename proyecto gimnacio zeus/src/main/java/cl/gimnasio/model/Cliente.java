package cl.gimnasio.model;

import java.util.Locale;

public class Cliente {
    private final String rut, nombre, correo, telefono;

    public Cliente(String rut, String nombre, String correo, String telefono) {
        this.rut = normalizarRut(rut);
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 100)
            throw new IllegalArgumentException("Ingrese un nombre de hasta 100 caracteres.");
        if (correo == null || correo.length() > 120 || !correo.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+"))
            throw new IllegalArgumentException("Ingrese un correo válido (ejemplo: nombre@dominio.cl).");
        if (telefono == null || !telefono.matches("[0-9]{9}"))
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        this.nombre = nombre.trim(); this.correo = correo; this.telefono = telefono;
    }

    // C4/C7: formato con guion, puntos opcionales y dígito verificador módulo 11.
    public static String normalizarRut(String texto) {
        if (texto == null) throw new IllegalArgumentException("Ingrese el RUT.");
        String entrada = texto.trim().toUpperCase(Locale.ROOT);
        if (!entrada.matches("(?:[1-9][0-9]{6,7}|[1-9][0-9]?\\.[0-9]{3}\\.[0-9]{3})-[0-9K]"))
            throw new IllegalArgumentException("RUT inválido. Use 12345678-5 o 12.345.678-5.");
        String rut = entrada.replace(".", "");
        if (!rut.matches("[1-9][0-9]{6,7}-[0-9K]"))
            throw new IllegalArgumentException("RUT inválido. Use 12345678-5.");
        int suma = 0, factor = 2;
        for (int i = rut.length()-3; i >= 0; i--) {
            suma += (rut.charAt(i)-'0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - suma % 11;
        char dv = resto == 11 ? '0' : resto == 10 ? 'K' : (char)('0'+resto);
        if (rut.charAt(rut.length()-1) != dv)
            throw new IllegalArgumentException("El dígito verificador del RUT es incorrecto.");
        return rut;
    }
    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    @Override public String toString() { return nombre + " (" + rut + ")"; }
}
