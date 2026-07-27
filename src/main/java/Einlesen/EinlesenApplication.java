package Einlesen;

import Home.HomeApplication;
import db.DB;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EinlesenApplication extends javafx.application.Application {
    public void createWindow() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(EinlesenApplication.class.getResource("einlesen-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 400);

        Stage stage = new Stage();
        stage.setOnCloseRequest(event -> {
            try {
                EinlesenController controller = fxmlLoader.getController();
                saveToDatabase(controller.getDateipfadField().getText(),
                        controller.getTrennzeichenField().getText());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });

        stage.setTitle("Einlesen");
        stage.setScene(scene);
        stage.show();
    }


    private void saveToDatabase(String dateipfad, String trennzeichen) throws SQLException {
        new Einlesen(dateipfad, trennzeichen);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        createWindow();
    }
}
