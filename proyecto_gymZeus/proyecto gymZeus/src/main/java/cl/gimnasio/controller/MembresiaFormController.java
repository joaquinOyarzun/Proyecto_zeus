package cl.gimnasio.controller;

import cl.gimnasio.dao.PersistenciaException;
import cl.gimnasio.model.*;
import cl.gimnasio.repository.GimnasioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.time.LocalDate;

public class MembresiaFormController {
    @FXML private Label titulo,codigo,mensaje,precioFinal;
    @FXML private ComboBox<Cliente> cliente;
    @FXML private ComboBox<String> tipo;
    @FXML private DatePicker fechaInicio,fechaTermino;
    @FXML private TextField precioBase,meses,cantidadClases,diasCongelacion,descuentoAnual,sesionesEntrenador;
    @FXML private GridPane mensual,anual;
    private GimnasioRepository repo;
    private Membresia original;
    private boolean guardado;

    @FXML private void initialize() {
        tipo.getItems().addAll("Mensual","Anual"); tipo.setValue("Mensual");
        fechaInicio.setValue(LocalDate.now()); fechaTermino.setValue(LocalDate.now().plusMonths(1).minusDays(1));
        tipo.valueProperty().addListener((obs,a,b)->{ actualizarTipo(); sugerirTermino(); });
        fechaInicio.valueProperty().addListener((obs,a,b)->{ sugerirTermino(); vistaPrecio(); });
        fechaTermino.valueProperty().addListener((obs,a,b)->vistaPrecio());
        cliente.valueProperty().addListener((obs,a,b)->vistaPrecio());
        meses.textProperty().addListener((obs,a,b)->sugerirTermino());
        for(TextField campo:new TextField[]{precioBase,meses,cantidadClases,diasCongelacion,descuentoAnual,sesionesEntrenador})
            campo.textProperty().addListener((obs,a,b)->vistaPrecio());
        actualizarTipo();
    }
    public void configurar(GimnasioRepository repo,Membresia original) {
        this.repo=repo; this.original=original; cliente.getItems().setAll(repo.listarClientes());
        if (original == null) {
            codigo.setText("Código automático al guardar");
            if (cliente.getItems().isEmpty()) {
                mensaje.setText("Primero registra un cliente desde la ventana principal.");
            }
            return;
        }
        titulo.setText("Editar membresía"); codigo.setText(original.getCodigo()+" | "+original.getEstado());
        // Seleccionar el cliente guardado usando su RUT.
        for (Cliente c : cliente.getItems()) {
            if (c.getRut().equals(original.getCliente().getRut())) {
                cliente.setValue(c);
                break;
            }
        }
        tipo.setValue(original.getTipo()); fechaInicio.setValue(original.getFechaInicio()); fechaTermino.setValue(original.getFechaTermino());
        precioBase.setText(String.valueOf(original.getPrecioBase()));
        if(original instanceof MembresiaMensual m) {
            meses.setText(""+m.getMeses()); cantidadClases.setText(""+m.getCantidadClases()); diasCongelacion.setText(""+m.getDiasCongelacion());
        } else if(original instanceof MembresiaAnual a) {
            descuentoAnual.setText(""+a.getDescuentoRenovacion()); sesionesEntrenador.setText(""+a.getSesionesEntrenador());
        }
        actualizarTipo();
    }
    private void actualizarTipo() {
        boolean esMensual="Mensual".equals(tipo.getValue()); mensual.setVisible(esMensual); mensual.setManaged(esMensual);
        anual.setVisible(!esMensual); anual.setManaged(!esMensual); vistaPrecio();
    }
    private int numero(TextField campo,String nombre) {
        try { int n=Integer.parseInt(campo.getText().trim()); if(n>0) return n; }
        catch(NumberFormatException e) { /* se informa el nombre del campo abajo */ }
        throw new IllegalArgumentException(nombre+" debe ser un número entero positivo.");
    }
    private Membresia construir(String id) {
        Estado estado=original==null?Estado.ACTIVA:original.getEstado(); int base=numero(precioBase,"Precio base");
        if("Mensual".equals(tipo.getValue())) return new MembresiaMensual(id,cliente.getValue(),fechaInicio.getValue(),fechaTermino.getValue(),base,estado,numero(meses,"Meses"),numero(cantidadClases,"Clases"),numero(diasCongelacion,"Días de congelación"));
        return new MembresiaAnual(id,cliente.getValue(),fechaInicio.getValue(),fechaTermino.getValue(),base,estado,numero(descuentoAnual,"Descuento"),numero(sesionesEntrenador,"Sesiones"));
    }
    // Vista previa con el mismo cálculo del modelo; no se escribe en la base de datos.
    private void vistaPrecio() {
        try {
            Membresia m=construir(original==null?"MEM-0001":original.getCodigo());
            precioFinal.setText("Precio final: "+AdminController.pesos(m.calcularPrecioFinal()));
        } catch(IllegalArgumentException e) { precioFinal.setText("Precio final: —"); }
    }
    // Sugerencia de término al crear; el usuario puede ajustar la fecha manualmente.
    private void sugerirTermino() {
        if(original!=null || fechaInicio.getValue()==null) return;
        try {
            int duracion="Mensual".equals(tipo.getValue())?numero(meses,"Meses"):12;
            LocalDate sugerida = fechaInicio.getValue().plusMonths(duracion).minusDays(1);
            if (sugerida.getYear() > 9999) {
                fechaTermino.setValue(null);
                return;
            }
            fechaTermino.setValue(sugerida);
        } catch(IllegalArgumentException | java.time.DateTimeException e) { /* el formulario informará al guardar */ }
    }
    @FXML private void guardar() {
        try {
            // Validar antes de reservar el código; en edición el código nunca cambia.
            Membresia m=construir(original==null?"MEM-0001":original.getCodigo());
            if(original==null) { m=construir(repo.siguienteCodigo()); repo.registrar(m); }
            else repo.editar(m);
            guardado=true; cancelar();
        } catch(IllegalArgumentException | IllegalStateException | PersistenciaException e) { mensaje.setText(e.getMessage()); }
    }
    @FXML private void cancelar() { codigo.getScene().getWindow().hide(); }
    public boolean isGuardado() { return guardado; }
}
