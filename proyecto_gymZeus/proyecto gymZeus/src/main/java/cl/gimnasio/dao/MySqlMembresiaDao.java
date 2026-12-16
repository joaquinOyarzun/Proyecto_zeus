package cl.gimnasio.dao;

import cl.gimnasio.database.DatabaseConnection;
import cl.gimnasio.model.*;
import java.sql.*;
import java.util.*;

public class MySqlMembresiaDao implements MembresiaDao {
    private static final String SELECT = "SELECT m.*, c.nombre, c.correo, c.telefono FROM membresia m JOIN cliente c ON m.rut_cliente=c.rut";
    @Override public List<Membresia> listarTodos() {
        List<Membresia> lista = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY m.codigo"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
            return lista;
        } catch (SQLException e) { throw error("listar membresías", e); }
    }
    @Override public Optional<Membresia> buscar(String codigo) {
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement(SELECT + " WHERE m.codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(mapear(rs)) : Optional.empty(); }
        } catch (SQLException e) { throw error("buscar membresía", e); }
    }
    @Override public String siguienteCodigo() {
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT ultimo FROM secuencia_membresia WHERE id=1"); ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new IllegalStateException("Falta inicializar la secuencia en MySQL.");
            int n = rs.getInt(1)+1;
            if (n > 9999) throw new IllegalStateException("Se agotaron los códigos MEM de cuatro dígitos.");
            return String.format(Locale.ROOT, "MEM-%04d", n);
        } catch (SQLException e) { throw error("generar código", e); }
    }
    // El código y la secuencia se guardan juntos; si falla el INSERT, se revierte todo.
    @Override public void insertar(Membresia m) {
        if (m.getEstado() != Estado.ACTIVA) {
            throw new IllegalArgumentException("Una nueva membresía debe estar ACTIVA.");
        }
        String sql = "INSERT INTO membresia (rut_cliente,tipo,fecha_inicio,fecha_termino,precio_base,meses,clases,dias_congelacion,descuento,sesiones,codigo,estado) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement sec = con.prepareStatement("UPDATE secuencia_membresia SET ultimo=ultimo+1 WHERE id=1 AND ultimo=?");
                 PreparedStatement ps = con.prepareStatement(sql)) {
                sec.setInt(1, Integer.parseInt(m.getCodigo().substring(4))-1);
                if (sec.executeUpdate()!=1) throw new IllegalStateException("El código cambió. Vuelva a guardar para generar otro.");
                datos(ps,m); ps.setString(11,m.getCodigo()); ps.setString(12,m.getEstado().getNombre());
                verificar(ps.executeUpdate()); con.commit();
            } catch (SQLException | RuntimeException e) { con.rollback(); throw e; }
        } catch (SQLException e) { throw error("registrar membresía", e); }
    }
    @Override public void actualizar(Membresia m) {
        String sql = "UPDATE membresia SET rut_cliente=?,tipo=?,fecha_inicio=?,fecha_termino=?,precio_base=?,meses=?,clases=?,dias_congelacion=?,descuento=?,sesiones=? WHERE codigo=? AND estado=? AND estado<>'VENCIDA'";
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            datos(ps,m); ps.setString(11,m.getCodigo()); ps.setString(12,m.getEstado().getNombre()); verificar(ps.executeUpdate());
        } catch (SQLException e) { throw error("editar membresía", e); }
    }
    @Override public void avanzarEstado(String codigo, Estado anterior, Estado siguiente) {
        // R1: el DAO también rechaza saltos, retrocesos y avances desde VENCIDA.
        if (anterior == null || anterior.siguiente() != siguiente) {
            throw new IllegalStateException("Solo se permite avanzar al estado siguiente.");
        }
        String sql = "UPDATE membresia SET estado=? WHERE codigo=? AND estado=? AND (? <> 'VENCIDA' OR fecha_termino < ?)";
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,siguiente.getNombre()); ps.setString(2,codigo); ps.setString(3,anterior.getNombre()); ps.setString(4,siguiente.getNombre());
            // Usar la misma fecha local que valida el modelo.
            ps.setDate(5,java.sql.Date.valueOf(java.time.LocalDate.now()));
            verificar(ps.executeUpdate());
        } catch (SQLException e) { throw error("avanzar estado", e); }
    }
    @Override public void eliminar(String codigo) {
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM membresia WHERE codigo=? AND estado<>'VENCIDA'")) {
            ps.setString(1,codigo); verificar(ps.executeUpdate());
        } catch (SQLException e) { throw error("eliminar membresía", e); }
    }
    @Override public List<Cliente> listarClientes() {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT rut,nombre,correo,telefono FROM cliente ORDER BY nombre"); ResultSet rs=ps.executeQuery()) {
            while(rs.next()) clientes.add(new Cliente(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)));
            return clientes;
        } catch (SQLException e) { throw error("listar clientes",e); }
    }
    @Override public void insertarCliente(Cliente c) {
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement("INSERT INTO cliente(rut,nombre,correo,telefono) VALUES (?,?,?,?)")) {
            ps.setString(1,c.getRut()); ps.setString(2,c.getNombre()); ps.setString(3,c.getCorreo()); ps.setString(4,c.getTelefono()); verificar(ps.executeUpdate());
        } catch (SQLException e) { throw error("registrar cliente",e); }
    }
    // Parámetros comunes de INSERT y UPDATE. Los datos de otro subtipo quedan NULL.
    private void datos(PreparedStatement ps, Membresia m) throws SQLException {
        ps.setString(1,m.getCliente().getRut()); ps.setString(2,m.getTipo());
        ps.setDate(3,java.sql.Date.valueOf(m.getFechaInicio())); ps.setDate(4,java.sql.Date.valueOf(m.getFechaTermino())); ps.setInt(5,m.getPrecioBase());
        for(int i=6;i<=10;i++) ps.setNull(i,Types.INTEGER);
        if(m instanceof MembresiaMensual mensual) {
            ps.setInt(6,mensual.getMeses()); ps.setInt(7,mensual.getCantidadClases()); ps.setInt(8,mensual.getDiasCongelacion());
        } else if(m instanceof MembresiaAnual anual) {
            ps.setInt(9,anual.getDescuentoRenovacion()); ps.setInt(10,anual.getSesionesEntrenador());
        }
    }
    private Membresia mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(rs.getString("rut_cliente"),rs.getString("nombre"),rs.getString("correo"),rs.getString("telefono"));
        String codigo=rs.getString("codigo"); java.time.LocalDate inicio=rs.getDate("fecha_inicio").toLocalDate(); java.time.LocalDate termino=rs.getDate("fecha_termino").toLocalDate();
        int base=rs.getInt("precio_base"); Estado estado=Estado.desdeNombre(rs.getString("estado"));
        return switch(rs.getString("tipo")) {
            case "Mensual" -> new MembresiaMensual(codigo,c,inicio,termino,base,estado,rs.getInt("meses"),rs.getInt("clases"),rs.getInt("dias_congelacion"));
            case "Anual" -> new MembresiaAnual(codigo,c,inicio,termino,base,estado,rs.getInt("descuento"),rs.getInt("sesiones"));
            default -> throw new SQLException("Tipo de membresía desconocido");
        };
    }
    private void verificar(int filas) {
        if(filas != 1) throw new IllegalStateException("No se modificó el registro. Actualice la tabla y compruebe su estado.");
    }
    private PersistenciaException error(String accion, SQLException e) {
        String mensaje = e.getErrorCode()==1062 ? "El código o RUT ya está registrado." : "No se pudo " + accion + ". Revise MySQL: " + e.getMessage();
        return new PersistenciaException(mensaje,e);
    }
}
