
package cl.gimnasio.repository;

import cl.gimnasio.dao.MembresiaDao;
import cl.gimnasio.model.*;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class GimnasioRepository {

    private final MembresiaDao dao;

    public GimnasioRepository(MembresiaDao dao) {
        this.dao = dao;
    }

    public List<Membresia> listar() {
        return dao.listarTodos();
    }

    public List<Cliente> listarClientes() {
        return dao.listarClientes();
    }

    public void registrarCliente(Cliente c) {
        dao.insertarCliente(c);
    }

    public String siguienteCodigo() {
        return dao.siguienteCodigo();
    }

    public Membresia buscar(String codigo) {
        Optional<Membresia> resultado = dao.buscar(codigo);

        if (resultado.isEmpty()) {
            throw new IllegalArgumentException("Membresía no encontrada.");
        }

        return resultado.get();
    }

    public void registrar(Membresia m) {

        if (m.getEstado() != Estado.ACTIVA) {
            throw new IllegalArgumentException(
                "Una nueva membresía debe estar ACTIVA.");
        }

        if (dao.buscar(m.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("El código ya existe.");
        }

        dao.insertar(m);
    }

    public void editar(Membresia m) {

        Membresia anterior = buscar(m.getCodigo());
        anterior.verificarEditable();

        if (anterior.getEstado() != m.getEstado()) {
            throw new IllegalStateException(
                "Use Avanzar estado para modificar el estado.");
        }

        dao.actualizar(m);
    }

    public void eliminar(String codigo) {
        buscar(codigo).verificarEditable();
        dao.eliminar(codigo);
    }

    // I3: búsqueda combinada con el tipo de membresía.
    public static boolean coincideFiltro(
            Membresia m, String texto, String tipo) {

        String busqueda = normalizarTexto(texto);

        boolean coincideTipo = tipo == null
                || tipo.equals("Todos")
                || tipo.equals(m.getTipo());

        if (busqueda.isEmpty()) {
            return coincideTipo;
        }

        String codigo = normalizarTexto(m.getCodigo());
        String nombre = normalizarTexto(m.getCliente().getNombre());
        String rut = normalizarTexto(m.getCliente().getRut());

        String busquedaRut = busqueda.replace(".", "");

        boolean coincideTexto = codigo.contains(busqueda)
                || nombre.contains(busqueda)
                || (!busquedaRut.isEmpty() && rut.contains(busquedaRut));

        return coincideTipo && coincideTexto;
    }

    // Permite buscar nombres sin escribir tildes.
    private static String normalizarTexto(String texto) {

        if (texto == null) {
            return "";
        }

        String limpio = texto.trim().toLowerCase(Locale.ROOT);

        return Normalizer.normalize(limpio, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    // R1: avanzar únicamente al siguiente estado.
    public void avanzar(String codigo) {

        Membresia m = buscar(codigo);

        dao.avanzarEstado(
                codigo,
                m.getEstado(),
                m.siguienteEstado()
        );
    }
}
