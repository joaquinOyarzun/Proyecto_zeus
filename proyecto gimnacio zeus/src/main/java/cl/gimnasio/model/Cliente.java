package cl.gimnasio.model;

import java.util.Locale;

public class Cliente {

    private final String rut;
    private final String nombre;
    private final String correo;
    private final String telefono;

    public Cliente(String rut, String nombre, String correo, String telefono) {

        this.rut = normalizarRut(rut);

        // Validar nombre.
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 100) {
            throw new IllegalArgumentException("Ingrese un nombre válido.");
        }

        // Validar correo electrónico.
        if (correo == null || correo.length() > 120
                || !correo.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+")
                || correo.startsWith(".")
                || correo.contains("..")
                || correo.contains(".@")) {
            throw new IllegalArgumentException("Ingrese un correo válido.");
        }

        // Validar teléfono.
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }

        this.nombre = nombre.trim();
        this.correo = correo;
        this.telefono = telefono;
    }

    // Validar el formato y dígito verificador del RUT.
    public static String normalizarRut(String texto) {

        if (texto == null) {
            throw new IllegalArgumentException("Ingrese el RUT.");
        }

        String entrada = texto.trim().toUpperCase(Locale.ROOT);

        if (!entrada.matches("(?:[1-9][0-9]{6,7}|[1-9][0-9]?\\.[0-9]{3}\\.[0-9]{3})-[0-9K]")) {
            throw new IllegalArgumentException("Formato de RUT inválido.");
        }

        String rut = entrada.replace(".", "");

        if (!rut.matches("[1-9][0-9]{6,7}-[0-9K]")) {
            throw new IllegalArgumentException("Formato de RUT inválido.");
        }

        int suma = 0;
        int factor = 2;

        // Calcular el dígito verificador.
        for (int i = rut.length() - 3; i >= 0; i--) {

            suma += (rut.charAt(i) - '0') * factor;

            if (factor == 7) {
                factor = 2;
            } else {
                factor++;
            }
        }

        int resto = 11 - suma % 11;
        char dv;

        if (resto == 11) {
            dv = '0';
        } else if (resto == 10) {
            dv = 'K';
        } else {
            dv = (char) ('0' + resto);
        }

        if (rut.charAt(rut.length() - 1) != dv) {
            throw new IllegalArgumentException("Dígito verificador incorrecto.");
        }

        return rut;
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}