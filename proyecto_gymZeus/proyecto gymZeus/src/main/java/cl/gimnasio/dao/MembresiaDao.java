package cl.gimnasio.dao;
import cl.gimnasio.model.*;
import java.util.List;
import java.util.Optional;

public interface MembresiaDao {
    List<Membresia> listarTodos();
    Optional<Membresia> buscar(String codigo);
    String siguienteCodigo();
    void insertar(Membresia membresia);
    void actualizar(Membresia membresia);
    void avanzarEstado(String codigo, Estado anterior, Estado siguiente);
    void eliminar(String codigo);
    List<Cliente> listarClientes();
    void insertarCliente(Cliente cliente);
}
