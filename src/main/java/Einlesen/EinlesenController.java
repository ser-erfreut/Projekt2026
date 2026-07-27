package Einlesen;
import Adresse.Adresse;
import Bestellung.Bestellung;
import User.User;
import db.DB;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javax.swing.*;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;
import java.util.ResourceBundle;

public class EinlesenController implements javafx.fxml.Initializable {
    @FXML
    private TextField dateipfadField;

    @FXML
    private TextField trennzeichenField;

    @FXML
    private TextArea textArea;

    @FXML
    private ProgressBar progressBar;

    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            loadDataFromDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadDataFromDatabase() throws SQLException {
        try {
            Einlesen einlesen = new Einlesen();
            if (!einlesen.getTrennzeichen().isEmpty()){
                trennzeichenField.setText(einlesen.getTrennzeichen());
            }
            if (!einlesen.getPfad().isEmpty()){
                dateipfadField.setText(einlesen.getPfad());
            }
        } catch (SQLException e) {
            throw e;
        }
    }


    public void onButtonEinlesen(ActionEvent actionEvent) throws SQLException {
        ArrayList<String> errors = new ArrayList<>();

        if (dateipfadField.getText().isEmpty()) {
            errors.add("Bitte geben Sie einen Dateipfad ein.");
        }
        if (trennzeichenField.getText().isEmpty()) {
            errors.add("Bitte geben Sie ein Trennzeichen ein.");
        }

        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Fehler");
            alert.setHeaderText("Ungültige Eingabe");
            alert.setContentText(String.join("\n", errors));
            alert.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Bestätigung erforderlich");
        alert.setHeaderText("Möchten Sie diese Aktion wirklich ausführen?");
        alert.setContentText("Wählen Sie Ja oder Nein.");

        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.NO) {
            return;
        }

        String dateipfad = dateipfadField.getText();

        CSV Daten = new CSV(dateipfad);
        String[] daten = Daten.readLinesFromFlatfile();

        String trennzeichen = trennzeichenField.getText();
        int total = daten.length;
        int i = 0;
        for (String line : daten) {
            i++;
            double progress = (double) (i + 1) / total;
            progressBar.setProgress(progress);
            String[] fields = line.split("\\|");

            try {
                User benutzer = new User(fields[0], fields[1], fields[2], fields[3], fields[4]);
                Adresse adresse = new Adresse(benutzer, fields[5], fields[6], fields[7], fields[8]);
                Bestellung bestellung = new Bestellung(adresse, fields[9], Double.parseDouble(fields[10]));
                textArea.appendText("Daten importiert: " + line + "\n");
            } catch (SQLException e) {
                textArea.appendText("Fehler beim Verarbeiten der Zeile: " + line + " - " + e.getMessage() + "\n");
            }
        }

        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Import abgeschlossen");
        info.setHeaderText(null);
        info.setContentText("Der Importvorgang wurde abgeschlossen.");
        info.showAndWait();
    }

    public TextField getDateipfadField() {
        return dateipfadField;
    }

    public TextField getTrennzeichenField() {
        return trennzeichenField;
    }
}
