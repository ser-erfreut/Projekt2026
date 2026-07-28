package Einlesen;

import Helper.Status;
import db.DB;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Einlesen {
    private String Pfad;
    private String Trennzeichen = "\\|";
    private String Errortext;

    public Einlesen(DB db){
        try {
            ResultSet daten = db.executeQuery("SELECT Pfad, Trennzeichen, Errortext FROM einlesen");

            if (daten.first()){
                this.Pfad = daten.getString("Pfad");
                this.Trennzeichen = daten.getString("Trennzeichen");
                this.Errortext = daten.getString("Errortext");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Einlesen(String Pfad, String Trennzeichen, String Errortext) {
        Pfad = Pfad.replace("\\", "\\\\");
        this.Pfad = Pfad;
        this.Trennzeichen = Trennzeichen;
        this.Errortext = Errortext;
    }

    public Status sendToDatabase(DB db, Status status){
        try {
            ResultSet daten = db.executeQuery("SELECT Pfad, Trennzeichen, Errortext FROM einlesen");
            if (!daten.first()){
                db.executeUpdate("INSERT INTO einlesen (Pfad, Trennzeichen, Errortext) VALUES ('" + Pfad + "', '" + Trennzeichen + "', '" + Errortext + "')");
            } else {
                db.executeUpdate("UPDATE einlesen SET Pfad = '" + Pfad
                        + "', Trennzeichen = '" + Trennzeichen
                        + "', Errortext = '" + Errortext + "'");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            status.setStatuscode(500);
            status.addErrorMessage("Fehler beim Speichern der Einlesen-Daten");
        }

        return status;
    }

    public String getPfad() {
        return Pfad;
    }

    public String getTrennzeichen() {
        return Trennzeichen;
    }

    public String getErrortext() {
        return Errortext;
    }
}
