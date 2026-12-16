import cl.gimnasio.model.*;
import java.time.LocalDate;

// Ejecutar con Java 21. No requiere JavaFX ni MySQL.
public class PruebaModelo {
    private static int pruebas;
    private static void verificar(boolean condicion, String nombre) {
        if (!condicion) throw new AssertionError(nombre);
        pruebas++;
        System.out.println("OK: " + nombre);
    }
    private static void rechazar(Runnable accion, String nombre) {
        try { accion.run(); } catch (IllegalArgumentException | IllegalStateException e) {
            verificar(true, nombre); return;
        }
        throw new AssertionError("No rechazó: " + nombre);
    }
    public static void main(String[] args) {
        Cliente c=new Cliente("11.111.111-1","Persona ficticia","demo@example.com","912345678");
        LocalDate inicio=LocalDate.of(2026,1,1), fin=LocalDate.of(2026,3,31);
        Membresia mensual=new MembresiaMensual("MEM-0001",c,inicio,fin,20000,Estado.ACTIVA,3,12,5);
        Membresia anual=new MembresiaAnual("MEM-0002",c,inicio,fin,105,Estado.ACTIVA,10,12);
        verificar(c.getRut().equals("11111111-1"),"RUT normalizado");
        verificar(new Cliente("22222222-2","Otra persona","otro@example.com","987654321").getRut().equals("22222222-2"),"segundo RUT de ejemplo");
        verificar(mensual.calcularPrecioFinal()==60000,"mensual precio por meses");
        verificar(anual.calcularPrecioFinal()==95,"anual descuento y redondeo");
        verificar(mensual.mostrarBeneficios().contains("5 días") && anual.mostrarBeneficios().contains("12 sesiones"),"interfaz polimórfica");
        verificar(mensual.siguienteEstado(fin)==Estado.SUSPENDIDA,"R1 activa solo avanza a suspendida");
        Membresia suspendida=new MembresiaMensual("MEM-0001",c,inicio,fin,20000,Estado.SUSPENDIDA,3,12,5);
        verificar(suspendida.mostrarBeneficios().contains("no disponible"),"congelación no disponible suspendida");
        rechazar(()->suspendida.siguienteEstado(fin),"no vence antes de finalizar fecha inclusiva");
        verificar(suspendida.siguienteEstado(fin.plusDays(1))==Estado.VENCIDA,"suspendida avanza a vencida");
        Membresia vencida=new MembresiaMensual("MEM-0001",c,inicio,fin,20000,Estado.VENCIDA,3,12,5);
        rechazar(vencida::verificarEditable,"vencida no editable ni eliminable");
        rechazar(()->vencida.siguienteEstado(fin.plusDays(1)),"vencida no avanza ni retrocede");
        rechazar(()->new Cliente("11111111-2","Persona","demo@example.com","912345678"),"RUT con DV incorrecto");
        rechazar(()->new Cliente("11..111111-1","Persona","demo@example.com","912345678"),"formato de RUT incorrecto");
        rechazar(()->new Cliente("11111111-1","Persona","correo-invalido","912345678"),"correo inválido");
        rechazar(()->new Cliente("11111111-1","Persona","persona..demo@correo.cl","912345678"),"correo con puntos consecutivos");
        rechazar(()->new Cliente("11111111-1","Persona",".persona@correo.cl","912345678"),"correo con punto inicial");
        rechazar(()->new Cliente("11111111-1","Persona","persona.@correo.cl","912345678"),"correo con punto antes del arroba");
        verificar(new Cliente("11111111-1","Persona","persona.demo@correo.cl","912345678").getCorreo().equals("persona.demo@correo.cl"),"correo válido con punto");
        rechazar(()->new Cliente("11111111-1","Persona","demo@example.com","123"),"teléfono inválido");
        rechazar(()->new MembresiaMensual("MEM-001",c,inicio,fin,20000,Estado.ACTIVA,3,12,5),"código inválido");
        rechazar(()->new MembresiaMensual("MEM-0001",c,fin,inicio,20000,Estado.ACTIVA,3,12,5),"fechas invertidas");
        rechazar(()->new MembresiaMensual("MEM-0001",c,inicio,fin,0,Estado.ACTIVA,3,12,5),"precio cero");
        rechazar(()->new MembresiaMensual("MEM-0001",c,inicio,fin,20000,Estado.ACTIVA,0,12,5),"meses cero");
        rechazar(()->new MembresiaMensual("MEM-0001",c,inicio,fin,20000,Estado.ACTIVA,3,0,5),"clases cero");
        rechazar(()->new MembresiaMensual("MEM-0001",c,inicio,fin,20000,Estado.ACTIVA,3,12,0),"congelación cero");
        rechazar(()->new MembresiaAnual("MEM-0002",c,inicio,fin,200000,Estado.ACTIVA,100,12),"descuento fuera de rango");
        rechazar(()->new MembresiaAnual("MEM-0002",c,inicio,fin,200000,Estado.ACTIVA,10,0),"sesiones cero");
        verificar(Estado.desdeNombre("ACTIVA") == Estado.ACTIVA, "recuperar estado activa");
        verificar(Estado.desdeNombre("SUSPENDIDA") == Estado.SUSPENDIDA, "recuperar estado suspendida");
        verificar(Estado.desdeNombre("VENCIDA") == Estado.VENCIDA, "recuperar estado vencida");
        verificar(Estado.ACTIVA.getNombre().equals("ACTIVA") && Estado.VENCIDA.toString().equals("VENCIDA"), "nombre para guardar y mostrar");
        rechazar(() -> Estado.desdeNombre("OTRO"), "estado desconocido");
        verificar(new Cliente("11111111-1", "Persona", " Persona+1@Gmail.com ", "+56 9 1234 5678").getCorreo().equals("Persona+1@Gmail.com"), "correo con espacios exteriores y signo más");
        for (String telefono : new String[]{"912345678", "9 1234 5678", "+56 9 1234 5678", "9-1234-5678", "56912345678", "(9) 1234 5678"}) {
            verificar(new Cliente("11111111-1", "Persona", "demo@example.com", telefono).getTelefono().equals("912345678"), "teléfono normalizado: " + telefono);
        }
        rechazar(() -> new Cliente("11111111-1", "Persona", "demo@correo!.cl", "912345678"), "dominio con signo inválido");
        rechazar(() -> new Cliente("11111111-1", "Persona", "demo@-correo.cl", "912345678"), "dominio con guion inicial");
        rechazar(() -> new Cliente("11111111-1", "Persona", "demo@correo-.cl", "912345678"), "dominio con guion final");
        rechazar(() -> new Cliente("11111111-1", "Persona", "demo@example.com", "9123a5678"), "teléfono con letra");
        System.out.println("TOTAL: " + pruebas + " pruebas correctas.");
    }
}
