package Bestellung;

import Helper.Datum;
import db.DB;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Date;
import java.sql.ResultSet;

public class BestellungController {

    // Filter
    @FXML private ChoiceBox<String> Wochentag;
    @FXML private ChoiceBox<String> Monat;
    @FXML private TextField Kunde;
    @FXML private TextField plz;
    @FXML private DatePicker DatumVon;
    @FXML private TextField Woche;
    @FXML private TextField Jahr;
    @FXML private  DatePicker DatumBis;

    // Tabelle
    @FXML private TextField Bestellsumme;

    @FXML private TableView<Row> tableView;
    @FXML private TableColumn<Row, Integer> colId;
    @FXML private TableColumn<Row, String> colStrasse;
    @FXML private TableColumn<Row, String> colHausnummer;
    @FXML private TableColumn<Row, String> colPlz;
    @FXML private TableColumn<Row, String> colOrt;
    @FXML private TableColumn<Row, String> colDatum;
    @FXML private TableColumn<Row, Double> colBetrag;
    @FXML private TableColumn<Row, Integer> colKundennummer;

    @FXML
    public void initialize() {
        Wochentag.getItems().addAll("","Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag","Samstag", "Sonntag");
        Monat.getItems().addAll("","Januar", "Februar", "März", "April", "Mai", "Juni",
                "Juli", "August", "September", "Oktober", "November", "Dezember");

        Jahr.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,4}") ? change : null
        ));

        plz.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,5}") ? change : null
        ));

        Kunde.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,10}") ? change : null
        ));

        Woche.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("^([0-4]?[0-9]|5[0-3])?$") ? change : null
        ));

        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colStrasse.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStrasse()));
        colHausnummer.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getHausnummer()));
        colPlz.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPlz()));
        colOrt.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOrt()));
        colDatum.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDatum()));
        colBetrag.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getBetrag()));
        colKundennummer.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getKundennummer()));
    }

    public void onButtonFiltern(ActionEvent actionEvent){
        try {
            int plz = 0;
            String sPlz = this.plz.getText();
            if (!sPlz.isEmpty()) {
                plz = Integer.parseInt(sPlz);
            }

            String sJahr = this.Jahr.getText();
            int Jahr = 0;
            if (!sJahr.isEmpty()){
                Jahr = Integer.parseInt(sJahr);
            }
            int WochentagValue = -1;
            if (this.Wochentag.getValue() != null) {
                WochentagValue = Datum.ermittleZahlZuWochentag(this.Wochentag.getValue());
            }

            int MonatValue = 0;
            if( this.Monat.getValue() != null){
                MonatValue = Datum.ermittleMonatUeberBezeichnung(this.Monat.getValue());
            }

            String KundeValue = this.Kunde.getText();
            String DatumVon = this.DatumVon.getValue() != null ? this.DatumVon.getValue().toString() : "";
            String DatumBis = this.DatumBis.getValue() != null ? this.DatumBis.getValue().toString() : "";
            String WocheValue = this.Woche.getText();

            DB db = new DB();
            String sql = "SELECT B.Id, A.Strasse, A.Hausnummer, A.PLZ, A.Ort, B.Datum, B.Betrag, A.userId FROM bestellungen B JOIN adressen A ON B.adressId = A.Id";
            sql += " WHERE 1=1";
            if (!KundeValue.isEmpty()) {
                sql += " AND A.userId = '" + KundeValue + "'";
            }
            if (plz != 0) {
                sql += " AND A.PLZ = " + plz;
            }
            if (!DatumVon.isEmpty()) {
                sql += " AND B.Datum >= '" + DatumVon + "'";
            }
            if (!DatumBis.isEmpty()) {
                sql += " AND B.Datum <= '" + DatumBis + "'";
            }
            if (!WocheValue.isEmpty()) {
                sql += " AND WEEKOFYEAR(B.Datum) = '" + WocheValue + "'";
            }
            if (Jahr != 0) {
                sql += " AND YEAR(B.Datum) = " + Jahr;
            }
            if (WochentagValue != -1) {
                sql += " AND WEEKDAY(B.Datum) = '" + WochentagValue + "'";
            }
            if (MonatValue != 0) {
                sql += " AND MONTH(B.Datum) = " + MonatValue;
            }

            ResultSet results = db.executeQuery(sql);

            ObservableList<Row> rows = FXCollections.observableArrayList();
            double sum = 0.0;
            while (results.next()) {
                int id = results.getInt("Id");
                String strasse = results.getString("Strasse");
                String hausnr = results.getString("Hausnummer");
                String plzTmp = results.getString("PLZ");
                String ort = results.getString("Ort");
                String datum = results.getString("Datum");
                double betrag = results.getDouble("Betrag");
                int kundennummer = results.getInt("userId");

                rows.add(new Row(id, strasse, hausnr, plzTmp, ort, datum, betrag, kundennummer));
                sum += betrag;
            }
            tableView.setItems(rows);

            this.Bestellsumme.setText(String.format("%.2f", sum));
            db.close();

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Fehler");
            alert.setHeaderText("Fehler beim Filtern der Daten");
            alert.setContentText("Es ist ein Fehler beim Filtern der Daten aufgetreten: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public static class Row {
        private final int id;
        private final String strasse;
        private final String hausnummer;
        private final String plz;
        private final String ort;
        private final String datum;
        private final double betrag;
        private final int kundennummer;

        public Row(int id, String strasse, String hausnummer, String plz, String ort, String datum, double betrag, int kundennummer) {
            this.id = id;
            this.strasse = strasse;
            this.hausnummer = hausnummer;
            this.plz = plz;
            this.ort = ort;
            this.datum = datum;
            this.betrag = betrag;
            this.kundennummer = kundennummer;
        }
        public int getId() { return id; }
        public String getStrasse() { return strasse; }
        public String getHausnummer() { return hausnummer; }
        public String getPlz() { return plz; }
        public String getOrt() { return ort; }
        public String getDatum() { return datum; }
        public double getBetrag() { return betrag; }
        public int getKundennummer() { return kundennummer; }
    }
}


