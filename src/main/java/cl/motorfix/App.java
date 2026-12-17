package cl.motorfix;

import cl.motorfix.controller.PrincipalController;
import cl.motorfix.dao.RepuestoDAO;
import cl.motorfix.dao.RepuestoDAOMySQL;
import cl.motorfix.dao.VehiculoDAO;
import cl.motorfix.dao.VehiculoDAOMySQL;
import cl.motorfix.repository.RepuestoRepository;
import cl.motorfix.repository.VehiculoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de JavaFX (ciclo de vida: main -> launch -> start). Es la "raiz de composicion":
 * aqui se elige la implementacion concreta del DAO y se inyecta en los Repository.
 * A partir de aqui, controlador y repositorio solo conocen las INTERFACES.
 */
public class App extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        RepuestoDAO repuestoDAO = new RepuestoDAOMySQL();
        VehiculoDAO vehiculoDAO = new VehiculoDAOMySQL(repuestoDAO);
        VehiculoRepository vehiculoRepository = new VehiculoRepository(vehiculoDAO);
        RepuestoRepository repuestoRepository = new RepuestoRepository(repuestoDAO);

        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/cl/motorfix/view/principal.fxml"));
        cargador.setControllerFactory(tipo -> new PrincipalController(vehiculoRepository, repuestoRepository));

        Scene escena = new Scene(cargador.load(), 1200, 620);
        escena.getStylesheets().add(App.class.getResource("/cl/motorfix/view/estilos.css").toExternalForm());
        escenario.setTitle("MotorFix - Taller mecánico y tienda de repuestos");
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
