package Bestellung;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class BestellungApplication extends javafx.application.Application {
    public void createWindow() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(BestellungApplication.class.getResource("bestellung-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 700, 500);
        Stage stage = new Stage();
        stage.setTitle("Bestellung");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        createWindow();
    }
}
