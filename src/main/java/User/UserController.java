package User;

import db.DB;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.ResultSet;

public class UserController {
    @FXML ChoiceBox<String> Auswahl;
    @FXML TextField inputField;
    @FXML TextArea Ergebnis;
    @FXML DatePicker DatumAb;

    @FXML
    public void initialize()  {
        Auswahl.getItems().addAll("Kunden mit meisten Umsatz", "Kundenumsatz nach Eintritt", "Custom Query");
        inputField.setVisible(false);
        DatumAb.setVisible(false);

        Auswahl.getSelectionModel().selectedItemProperty().addListener((obs, alt, neu) -> {
            inputField.clear();
            inputField.setVisible(false);
            DatumAb.setVisible(false);

            if (neu == null) return;

            switch (neu) {
                case "Kundenumsatz nach Eintritt" -> {
                    DatumAb.setVisible(true);
                }
                case "Custom Query" -> {
                    inputField.setVisible(true);
                    inputField.setPromptText("Geben Sie hier Ihre benutzerdefinierte SQL-Abfrage ein");
                }
            }
        });
    }
    public void onButtonFiltern(ActionEvent actionEvent) {
        if (Auswahl.getValue() == null) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Fehler");
            error.setHeaderText("Keine Auswahl getroffen");
            error.setContentText("Bitte wählen Sie eine Option aus der Dropdown-Liste aus.");
            error.showAndWait();
            return;
        }

        String sqlQuery = "";
        String wert = "";
        switch(Auswahl.getValue()) {
            case "Kunden mit meisten Umsatz":
                sqlQuery = "SELECT u.Id, u.Vorname, u.Nachname, SUM(b.Betrag) AS Gesamtumsatz " +
                        "FROM user u " +
                        "JOIN Adressen A ON u.id = a.userId " +
                        "JOIN Bestellungen b ON a.id = b.adressId " +
                        "GROUP BY u.Id " +
                        "ORDER BY Gesamtumsatz DESC;";
                break;
            case "Kundenumsatz nach Eintritt":
                wert = DatumAb.getValue() != null ? DatumAb.getValue().toString() : "";
                if (wert.isEmpty()) {
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setTitle("Fehler");
                    error.setHeaderText("Ungültiges Datum");
                    error.setContentText("Bitte wählen Sie ein gültiges Datum aus.");
                    error.showAndWait();
                    return;
                }

                sqlQuery = "SELECT u.Id, u.Vorname, u.Nachname, SUM(b.Betrag) AS Gesamtumsatz " +
                        "FROM user u " +
                        "JOIN Adressen A ON u.id = a.userId " +
                        "JOIN Bestellungen b ON a.id = b.adressId " +
                        "WHERE u.DatumSeit >= '" + wert + "' " +
                        "GROUP BY u.Id " +
                        "ORDER BY Gesamtumsatz DESC;";
                break;
            case "Custom Query":
                wert = inputField.getText();
                sqlQuery = wert;
                break;
        }

        if (sqlQuery.isEmpty()) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Fehler");
            error.setHeaderText("Ungültige Abfrage");
            error.setContentText("Die eingegebene SQL-Abfrage ist ungültig.");
            error.showAndWait();
            return;
        }

        try {
            DB db = new DB();
            ResultSet rs = db.executeQuery(sqlQuery);
            db.close();

            StringBuilder resultText = new StringBuilder();
            int columnCount = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    resultText.append(rs.getString(i)).append("\t");
                }
                resultText.append("\n");
            }
            Ergebnis.setText(resultText.toString());
        } catch (Exception e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Fehler");
            error.setHeaderText("Datenbankfehler");
            error.setContentText("Beim Zugriff auf die Datenbank ist ein Fehler aufgetreten.");
            error.showAndWait();
        }
    }
}
