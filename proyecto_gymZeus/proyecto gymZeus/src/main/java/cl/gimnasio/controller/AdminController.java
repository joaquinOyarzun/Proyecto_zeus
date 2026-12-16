package cl.gimnasio.controller;

import cl.gimnasio.dao.PersistenciaException;
import cl.gimnasio.model.*;
import cl.gimnasio.repository.GimnasioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;

public class AdminController {
    @FXML private Label total, suma, detalle, mensaje;
    @FXML private TextField buscar;
    @FXML private ComboBox<String> filtroTipo;
    @FXML private TableView<Membresia> tabla;
    @FXML private TableColumn<Membresia,String> colCodigo,colTipo,colCliente,colRut,colEstado,colPrecio,colInicio,colTermino;
    private final ObservableList<Membresia> datos=FXCollections.observableArrayList();
    private final FilteredList<Membresia> filtradas=new FilteredList<>(datos);
    private GimnasioRepository repo;

    @FXML private void initialize() {
        columna(colCodigo,Membresia::getCodigo); columna(colTipo,Membresia::getTipo);
        columna(colCliente,m->m.getCliente().getNombre()); columna(colRut,m->m.getCliente().getRut());
        columna(colEstado,m->m.getEstado().getNombre()); columna(colPrecio,m->pesos(m.calcularPrecioFinal()));
        columna(colInicio,m->m.getFechaInicio().toString()); columna(colTermino,m->m.getFechaTermino().toString());
        filtroTipo.getItems().addAll("Todos","Mensual","Anual"); filtroTipo.setValue("Todos");
        SortedList<Membresia> ordenadas=new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty()); tabla.setItems(ordenadas);
        buscar.textProperty().addListener((obs,a,b)->filtrar());
        filtroTipo.valueProperty().addListener((obs,a,b)->filtrar());
        tabla.getSelectionModel().selectedItemProperty().addListener((obs,a,b)->mostrarDetalle(b));
        filtrar();
    }
    public void configurar(GimnasioRepository repo) { this.repo=repo; refrescar(); }
    private void columna(TableColumn<Membresia,String> col, Function<Membresia,String> valor) {
        col.setCellValueFactory(c->new SimpleStringProperty(valor.apply(c.getValue())));
    }
    // I3: búsqueda en tiempo real Y filtro de tipo, no uno u otro.
    private void filtrar() {
        String texto = buscar.getText();
        String tipo = filtroTipo.getValue();
        filtradas.setPredicate(m -> GimnasioRepository.coincideFiltro(m, texto, tipo));
        total.setText("Membresías visibles: "+filtradas.size()+" / "+datos.size());
        // Sumar los precios de las membresías que cumplen ambos filtros.
        double valorTotal = 0;
        for (Membresia m : filtradas) {
            valorTotal += m.calcularPrecioFinal();
        }
        suma.setText("Valor final visible: " + pesos(valorTotal));
    }
    private void mostrarDetalle(Membresia m) {
        if(m==null) { detalle.setText("Selecciona una membresía"); return; }
        Beneficiable beneficio=m;
        detalle.setText(m.getCodigo()+" | "+beneficio.mostrarBeneficios()+" | Precio final: "+pesos(m.calcularPrecioFinal()));
    }
    @FXML private void refrescar() { ejecutar(()->{ recargar(); mensaje.setText("Datos actualizados."); }); }
    private void recargar() { datos.setAll(repo.listar()); filtrar(); }
    private Membresia seleccion() {
        Membresia m=tabla.getSelectionModel().getSelectedItem();
        if(m==null) throw new IllegalArgumentException("Selecciona una membresía primero.");
        return m;
    }
    @FXML private void nuevaMembresia() { ejecutar(()->abrirMembresia(null)); }
    @FXML private void editar() { ejecutar(()->{ Membresia m=repo.buscar(seleccion().getCodigo()); m.verificarEditable(); abrirMembresia(m); }); }
    @FXML private void avanzarEstado() { ejecutar(()->{ repo.avanzar(seleccion().getCodigo()); recargar(); mensaje.setText("Estado actualizado."); }); }
    @FXML private void eliminar() { ejecutar(()->{
        Membresia m=repo.buscar(seleccion().getCodigo()); m.verificarEditable();
        Alert alerta=new Alert(Alert.AlertType.CONFIRMATION,"¿Eliminar "+m.getCodigo()+"?",ButtonType.OK,ButtonType.CANCEL);
        alerta.initOwner(tabla.getScene().getWindow());
        if(alerta.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK) {
            repo.eliminar(m.getCodigo()); recargar(); mensaje.setText("Membresía eliminada.");
        }
    }); }
    @FXML private void nuevoCliente() { ejecutar(()->{
        FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/registro.fxml"));
        Stage ventana=ventana(loader,"Registrar cliente");
        ClienteFormController c=loader.getController(); c.configurar(repo);
        ventana.showAndWait(); if(c.isGuardado()) mensaje.setText("Cliente registrado.");
    }); }
    private void abrirMembresia(Membresia m) throws IOException {
        FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/membresiaForm.fxml"));
        Stage ventana=ventana(loader,m==null?"Nueva membresía":"Editar membresía");
        MembresiaFormController c=loader.getController(); c.configurar(repo,m);
        ventana.showAndWait(); if(c.isGuardado()) { recargar(); mensaje.setText("Membresía guardada."); }
    }
    private Stage ventana(FXMLLoader loader,String titulo) throws IOException {
        Stage v=new Stage(); v.initOwner(tabla.getScene().getWindow()); v.initModality(Modality.WINDOW_MODAL);
        v.setTitle(titulo); v.setScene(new Scene(loader.load())); return v;
    }
    private void ejecutar(Accion accion) {
        try { accion.realizar(); }
        catch(IllegalArgumentException | IllegalStateException | PersistenciaException e) { mensaje.setText(e.getMessage()); }
        catch(IOException e) { mensaje.setText("No se pudo abrir el formulario: "+e.getMessage()); }
    }
    @FunctionalInterface private interface Accion { void realizar() throws IOException; }
    public static String pesos(double valor) { return "$"+NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor); }
}
