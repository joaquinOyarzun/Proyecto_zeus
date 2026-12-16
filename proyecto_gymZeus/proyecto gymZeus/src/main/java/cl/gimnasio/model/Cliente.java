package cl.gimnasio.model;

import java.util.Locale;

public class Cliente {

    private final String rut;
    private final String nombre;
    private final String correo;
    private final String telefono;

    public Cliente(String rut, String nombre, String correo, String telefono) {

        this.rut = normalizarRut(rut);

        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 100) {
            throw new IllegalArgumentException("Ingrese un nombre válido.");
        }

        this.nombre = nombre.trim();
        this.correo = validarCorreo(correo);
        this.telefono = normalizarTelefono(telefono);
    }

    private static String validarCorreo(String correo) {
        correo = correo == null ? "" : correo.trim();

        if (correo.length() > 120
                || !correo.matches("[^\\s@]+@[\\p{L}\\p{N}-]+(?:\\.[\\p{L}\\p{N}-]+)+")
                || correo.startsWith(".")
                || correo.contains("..")
                || correo.contains(".@")) {
            throw new IllegalArgumentException(
                    "Ingrese un correo válido, por ejemplo nombre@gmail.com.");
        }

        String dominio = correo.substring(correo.indexOf('@') + 1);
        for (String parte : dominio.split("\\.")) {
            if (parte.startsWith("-") || parte.endsWith("-")) {
                throw new IllegalArgumentException("El dominio del correo no es válido.");
            }
        }
        return correo;
    }

    private static String normalizarTelefono(String telefono) {
        telefono = telefono == null ? "" : telefono.replaceAll("[\\s()-]", "");

        if (telefono.startsWith("+56")) {
            telefono = telefono.substring(3);
        } else if (telefono.matches("56[0-9]{9}")) {
            telefono = telefono.substring(2);
        }

        if (!telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException(
                    "Ingrese un teléfono de 9 dígitos, con o sin +56.");
        }
        return telefono;
    }

    // Validar el RUT y calcular su dígito verificador.
    public static String normalizarRut(String texto) {

        if (texto == null) {
            throw new IllegalArgumentException("Ingrese el RUT.");
        }

        String entrada = texto.trim().toUpperCase(Locale.ROOT);

        if (!entrada.matches("(?:[1-9][0-9]{6,7}|[1-9][0-9]?\\.[0-9]{3}\\.[0-9]{3})-[0-9K]")) {
            throw new IllegalArgumentException("Formato de RUT inválido.");
        }

        String rut = entrada.replace(".", "");
        int suma = 0;
        int factor = 2;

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
            throw new IllegalArgumentException(
                    "Dígito verificador del RUT incorrecto.");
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
