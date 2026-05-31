package pbo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class PBO extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DatabaseHandler.createTable();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/pbo.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1050, 700);

        stage.setTitle("PBO Mahasiswa Manager");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
