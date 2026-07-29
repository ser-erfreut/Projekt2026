package Einlesen;
import Adresse.Adresse;
import Bestellung.Bestellung;
import Helper.Datum;
import Helper.Status;
import User.User;
import db.DB;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;
import java.util.ResourceBundle;

public class EinlesenController implements javafx.fxml.Initializable {
    @FXML private TextField dateipfadField;
    @FXML private TextField trennzeichenField;
    @FXML private TextArea textArea;
    @FXML private ProgressBar progressBar;

    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadDataFromDatabase();
        progressBar.setVisible(false);
    }

    private void loadDataFromDatabase() {
        try {
            DB db = new DB();
            Einlesen einlesen = new Einlesen(db);
            if (!einlesen.getTrennzeichen().isEmpty()){
                trennzeichenField.setText(einlesen.getTrennzeichen());
            }
            if (!einlesen.getPfad().isEmpty()){
                dateipfadField.setText(einlesen.getPfad());
            }

            if (!einlesen.getErrortext().isEmpty()){
                textArea.setText(einlesen.getErrortext());
            }
        } catch (SQLException e) {
            Alert warning = new Alert(Alert.AlertType.WARNING);
            warning.setTitle("Warnung");
            warning.setHeaderText("Fehler beim Laden der Daten");
            warning.setContentText("Es konnte nicht auf die Datenbank zugegriffen werden. Bitte überprüfen Sie Ihre Verbindung.");
            warning.showAndWait();
            e.printStackTrace();
        }
    }


    public void onButtonEinlesen(ActionEvent actionEvent) throws SQLException {
        Status status = new Status();
        String dateipfad = dateipfadField.getText();
        String trennzeichen = trennzeichenField.getText();
        EinlesenHelper.validateInput(status, dateipfad, trennzeichen);

        if (status.getStatuscode() == 400) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Fehler");
            alert.setHeaderText("Ungültige Eingabe");
            alert.setContentText(String.join("\n", status.getErrorMessages()));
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

        clearFields();
        progressBar.setVisible(true);
        trennzeichen = trennzeichen.replace("|", "\\|");

        Task<String> task = getImport(trennzeichen, dateipfad);
        progressBar.progressProperty().bind(task.progressProperty());
        task.setOnSucceeded(e -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Import abgeschlossen");
            info.setHeaderText(null);
            info.setContentText("Der Importvorgang wurde abgeschlossen.");
            info.showAndWait();
            progressBar.setVisible(false);

            textArea.setText(task.getValue());
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            ex.printStackTrace();
            textArea.appendText(ex + "\n");

            Alert fehler = new Alert(Alert.AlertType.ERROR);
            fehler.setTitle("Fehler");
            fehler.setHeaderText("Fehler beim Import");
            fehler.setContentText("Es ist ein Fehler beim Import aufgetreten: " + ex.getMessage());
            fehler.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @NotNull
    private Task<String> getImport(String trennzeichen, String dateipfad) {
        Task<String> task = new Task<>() {
            @Override
            protected String call() {
                CSV daten = new CSV(dateipfad, trennzeichen);
                String[] lines = daten.readLinesFromFlatfile();

                if (lines == null) {
                    throw new IllegalStateException("Datei konnte nicht gelesen werden.");
                }

                StringBuilder TmptextArea;
                try {
                    DB db = new DB();
                    int total = lines.length;
                    TmptextArea = new StringBuilder();

                    for (int i = 0; i < total; i++) {
                        if (isCancelled()) break;
                        EinlesenHelper.verarbeiteZeile(db, lines[i], trennzeichen, TmptextArea);
                        updateProgress(i + 1, total);
                    }
                    db.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                return TmptextArea.toString();
            }
        };
        return task;
    }

    public void clearFields() {
        textArea.clear();
    }

    public TextField getDateipfadField() {
        return dateipfadField;
    }

    public TextField getTrennzeichenField() {
        return trennzeichenField;
    }

    public TextArea getErrortextField() {
        return textArea;
    }

    public void onButtonExport(ActionEvent actionEvent) {
        Status status = new Status();
        String dateipfad = dateipfadField.getText();
        String trennzeichen = trennzeichenField.getText();
        EinlesenHelper.validateInput(status, dateipfad, trennzeichen);

        if (status.getStatuscode() == 400) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Fehler");
            alert.setHeaderText("Ungültige Eingabe");
            alert.setContentText(String.join("\n", status.getErrorMessages()));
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

        clearFields();
        progressBar.setVisible(true);

        Task<Void> task = getExport(dateipfad, trennzeichen);
        progressBar.progressProperty().bind(task.progressProperty());
        task.setOnSucceeded(e -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Export abgeschlossen");
            info.setHeaderText(null);
            info.setContentText("Der Exportvorgang wurde abgeschlossen.");
            info.showAndWait();
            progressBar.setVisible(false);
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            ex.printStackTrace();
            textArea.appendText(ex + "\n");

            Alert fehler = new Alert(Alert.AlertType.ERROR);
            fehler.setTitle("Fehler");
            fehler.setHeaderText("Fehler beim Export");
            fehler.setContentText("Es ist ein Fehler beim Export aufgetreten: " + ex.getMessage());
            fehler.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public Task<Void> getExport(String dateipfad, String trennzeichen){
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                try {
                    updateProgress(0, 3);
                    String Timestamp = String.valueOf(System.currentTimeMillis());
                    DB db = new DB();
                    ResultSet user = User.getAllUser(db);
                    String dateinameUser = dateipfad + Timestamp + "_user.csv";
                    CSV userData = new CSV(dateinameUser,trennzeichen);
                    userData.writeLinesToFlatfile(user);
                    updateProgress(1, 3);

                    String dateinameAdressen = dateipfad + Timestamp + "_adressen.csv";
                    CSV adressData = new CSV(dateinameAdressen,trennzeichen);
                    ResultSet adressen = Adresse.getAllAdressen(db);
                    adressData.writeLinesToFlatfile(adressen);
                    updateProgress(2, 3);

                    String dateinameBestellungen = dateipfad + Timestamp + "_bestellungen.csv";
                    CSV bestellData = new CSV(dateinameBestellungen,trennzeichen);
                    ResultSet bestellungen = Bestellung.getAllBestellungen(db);
                    bestellData.writeLinesToFlatfile(bestellungen);
                    updateProgress(3, 3);

                    db.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                return null;
            }
        };
        return task;
    }
}
