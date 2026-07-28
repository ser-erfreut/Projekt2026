package Einlesen;

import Helper.Status;
import db.DB;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.checkerframework.checker.units.qual.A;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Statement;

public class EinlesenApplication extends javafx.application.Application {
    public void createWindow() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(EinlesenApplication.class.getResource("einlesen-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 950, 420);

        Stage stage = new Stage();
        stage.setOnCloseRequest(event -> {
            try {
                EinlesenController controller = fxmlLoader.getController();
                saveToDatabase(controller.getDateipfadField().getText(),
                        controller.getTrennzeichenField().getText(),
                        controller.getErrortextField().getText());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });

        stage.setTitle("Einlesen");
        stage.setScene(scene);
        stage.show();
    }


    private void saveToDatabase(String dateipfad, String trennzeichen, String text) throws SQLException {
        Einlesen einlesen = new Einlesen(dateipfad, trennzeichen, text);
        DB db = new DB();
        Status status = new Status();
        einlesen.sendToDatabase(db, status);
        db.close();

        if (status.getStatuscode() == 400) {
            Alert warning = new Alert(Alert.AlertType.WARNING);
            warning.setTitle("Fehler");
            warning.setHeaderText("Fehler beim Speichern der Daten");
            warning.setContentText("Es konnte nicht auf die Datenbank zugegriffen werden. Bitte überprüfen Sie Ihre Verbindung.");
            warning.showAndWait();
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        createWindow();
    }
}
