import cl.gimnasio.dao.*;
import cl.gimnasio.model.*;
import cl.gimnasio.repository.GimnasioRepository;
import java.time.LocalDate;
import java.util.*;

// DAO de prueba solamente: permite verificar reglas sin instalar MySQL.
// La aplicación real nunca utiliza este DAO.
public class PruebaRepositorio {
    private static int total;
    private static final Cliente CLIENTE = new Cliente("11111111-1", "Persona Ficticia", "demo@example.com", "912345678");
    private static final LocalDate INICIO = LocalDate.now().minusMonths(3);
    private static final LocalDate FIN = LocalDate.now().minusDays(1);

    private static Membresia mensual(String codigo, Estado estado) {
        return new MembresiaMensual(codigo, CLIENTE, INICIO, FIN, 20000, estado, 3, 12, 5);
    }
    private static void verificar(boolean condicion, String nombre) {
        if (!condicion) throw new AssertionError(nombre);
        total++;
        System.out.println("OK: " + nombre);
    }
    private static void rechazar(Runnable accion, String nombre) {
        try { accion.run(); }
        catch (IllegalArgumentException | IllegalStateException e) {
            verificar(!e.getMessage().isBlank(), nombre);
            return;
        }
        throw new AssertionError("No rechazó: " + nombre);
    }
    public static void main(String[] args) {
        GimnasioRepository repo = new GimnasioRepository(new DaoPrueba());
        Membresia m = mensual("MEM-0001", Estado.ACTIVA);
        repo.registrar(m);
        verificar(repo.listar().size() == 1, "alta activa");
        rechazar(() -> repo.registrar(m), "código duplicado");
        rechazar(() -> repo.registrar(mensual("MEM-0002", Estado.SUSPENDIDA)), "alta no activa");
        rechazar(() -> repo.editar(mensual("MEM-0001", Estado.VENCIDA)), "no saltar mediante edición");
        repo.avanzar("MEM-0001");
        verificar(repo.buscar("MEM-0001").getEstado() == Estado.SUSPENDIDA, "activa a suspendida");
        rechazar(() -> repo.editar(m), "no retroceder mediante edición");
        repo.avanzar("MEM-0001");
        verificar(repo.buscar("MEM-0001").getEstado() == Estado.VENCIDA, "suspendida a vencida");
        rechazar(() -> repo.editar(mensual("MEM-0001", Estado.VENCIDA)), "no editar vencida");
        rechazar(() -> repo.eliminar("MEM-0001"), "no eliminar vencida");
        rechazar(() -> repo.avanzar("MEM-0001"), "no avanzar vencida");
        repo.registrar(mensual("MEM-0002", Estado.ACTIVA));
        repo.eliminar("MEM-0002");
        verificar(repo.listar().size() == 1, "eliminar activa");
        rechazar(() -> repo.buscar("MEM-9999"), "código inexistente");
        verificar(GimnasioRepository.coincideFiltro(m,"persona","Mensual"), "I3 nombre y tipo coinciden");
        verificar(!GimnasioRepository.coincideFiltro(m,"persona","Anual"), "I3 rechaza tipo incorrecto");
        verificar(!GimnasioRepository.coincideFiltro(m,"nadie","Mensual"), "I3 rechaza texto incorrecto");
        verificar(GimnasioRepository.coincideFiltro(m,"11.111.111-1","Todos"), "I3 RUT con puntos");
        verificar(GimnasioRepository.coincideFiltro(m,"mem-0001","Todos"), "I3 código sin distinguir mayúsculas");
        verificar(GimnasioRepository.coincideFiltro(m,"","Mensual"), "I3 filtro sin texto");
        rechazar(() -> new MembresiaMensual("MEM-0003",CLIENTE,INICIO,LocalDate.of(10000,1,1),1000,Estado.ACTIVA,1,1,1), "fecha fuera de MySQL");
        Cliente conTilde = new Cliente("11111111-1", "Joaquín Pérez", "demo@example.com", "912345678");
        Membresia conNombre = new MembresiaMensual("MEM-0004", conTilde, INICIO, INICIO.plusMonths(1), 20000, Estado.ACTIVA, 1, 8, 5);
        verificar(GimnasioRepository.coincideFiltro(conNombre, "Joaquin", "Mensual"), "I3 sin tilde");
        verificar(GimnasioRepository.coincideFiltro(conNombre, "JOAQUIN PEREZ", "Todos"), "I3 sin mayúsculas ni tildes");
        verificar(!GimnasioRepository.coincideFiltro(conNombre, ".", "Todos"), "I3 punto no devuelve todos");
        MySqlMembresiaDao dao = new MySqlMembresiaDao();
        rechazar(() -> dao.avanzarEstado("MEM-0001",Estado.ACTIVA,Estado.VENCIDA), "DAO rechaza salto antes de conectar");
        rechazar(() -> dao.avanzarEstado("MEM-0001",Estado.SUSPENDIDA,Estado.ACTIVA), "DAO rechaza retroceso antes de conectar");
        rechazar(() -> dao.insertar(mensual("MEM-0002",Estado.SUSPENDIDA)), "DAO rechaza alta suspendida antes de conectar");
        System.out.println("TOTAL: " + total + " pruebas correctas.");
    }
    private static class DaoPrueba implements MembresiaDao {
        private final Map<String,Membresia> registros = new HashMap<>();
        public List<Membresia> listarTodos() { return new ArrayList<>(registros.values()); }
        public Optional<Membresia> buscar(String codigo) { return Optional.ofNullable(registros.get(codigo)); }
        public String siguienteCodigo() { return "MEM-0001"; }
        public void insertar(Membresia m) { registros.put(m.getCodigo(),m); }
        public void actualizar(Membresia m) { registros.put(m.getCodigo(),m); }
        public void avanzarEstado(String codigo, Estado anterior, Estado siguiente) { registros.put(codigo,mensual(codigo,siguiente)); }
        public void eliminar(String codigo) { registros.remove(codigo); }
        public List<Cliente> listarClientes() { return List.of(CLIENTE); }
        public void insertarCliente(Cliente c) { }
    }
}
