package User;

import Adresse.Adresse;
import Bestellung.Bestellung;
import Einlesen.CSV;
import db.DB;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserController {
    @FXML ChoiceBox<String> Auswahl;
    @FXML TextField inputField;
    @FXML TextArea Ergebnis;
    @FXML DatePicker DatumAb;
    @FXML ProgressBar progressBar;

    @FXML
    public void initialize()  {
        Auswahl.getItems().addAll("Kunden mit meisten Umsatz", "Kundenumsatz nach Eintritt", "Custom Query");
        inputField.setVisible(false);
        DatumAb.setVisible(false);

        progressBar.setVisible(false);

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

        String auswahl = Auswahl.getValue();
        String datumAb = DatumAb.getValue() != null ? DatumAb.getValue().toString() : null;
        String sqlQuery = UserHelper.createSqlQuery(auswahl, datumAb, inputField.getText());
        if (sqlQuery.isEmpty()) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Fehler");
            error.setHeaderText("Ungültige Abfrage");
            error.setContentText("Die eingegebene SQL-Abfrage ist ungültig.");
            error.showAndWait();
            return;
        }

        progressBar.setVisible(true);


        Task<String> task = executeQuery(sqlQuery);
        progressBar.progressProperty().bind(task.progressProperty());
        task.setOnSucceeded(e -> {
            progressBar.setVisible(false);
            Ergebnis.setText(task.getValue().toString());
        });

        new Thread(task).start();
    }

    public Task<String> executeQuery(String sqlQuery){
        Task<String> task = new Task<>() {
            @Override
            protected String call() {
                try {
                    updateProgress(0, 1);
                    DB db = new DB();
                    ResultSet rs = db.executeQuery(sqlQuery);
                    db.close();
                    updateProgress(1, 1);

                    StringBuilder resultText = new StringBuilder();
                    int columnCount = rs.getMetaData().getColumnCount();
                    int max = rs.last() ? rs.getRow() : 0;
                    rs.first();
                    updateProgress(0, max);
                    while (rs.next()) {
                        updateProgress(rs.getRow(), max);
                        for (int i = 1; i <= columnCount; i++) {
                            resultText.append(rs.getString(i)).append("\t");
                        }
                        resultText.append("\n");
                    }

                    return resultText.toString();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        };
        return task;
    }
}
