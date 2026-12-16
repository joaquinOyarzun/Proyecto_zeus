package cl.gimnasio;
import cl.gimnasio.controller.AdminController;
import cl.gimnasio.dao.MySqlMembresiaDao;
import cl.gimnasio.repository.GimnasioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/admin.fxml"));
        Scene scene = new Scene(loader.load());
        AdminController controller = loader.getController();
        controller.configurar(new GimnasioRepository(new MySqlMembresiaDao()));
        stage.setTitle("gymZeus | Gestión de membresías"); stage.setScene(scene);
        stage.setMinWidth(850); stage.setMinHeight(520); stage.show();
    }
    public static void main(String[] args) { launch(args); }
}
