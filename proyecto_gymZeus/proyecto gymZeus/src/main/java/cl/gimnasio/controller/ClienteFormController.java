package cl.gimnasio.controller;

import cl.gimnasio.dao.PersistenciaException;
import cl.gimnasio.model.Cliente;
import cl.gimnasio.repository.GimnasioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ClienteFormController {
    @FXML private TextField rut, nombre, correo, telefono;
    @FXML private Label mensaje;
    private GimnasioRepository repo;
    private boolean guardado;

    public void configurar(GimnasioRepository repo) {
        this.repo = repo;
    }

    @FXML
    private void registrar() {
        try {
            Cliente cliente = new Cliente(rut.getText(), nombre.getText(),
                    correo.getText(), telefono.getText());
            repo.registrarCliente(cliente);
            guardado = true;
            cancelar();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        mensaje.getScene().getWindow().hide();
    }

    public boolean isGuardado() {
        return guardado;
    }
}
