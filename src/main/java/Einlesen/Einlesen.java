package Einlesen;

import db.DB;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Einlesen {
    private String Pfad;
    private String Trennzeichen = "\\|";

    public Einlesen() throws SQLException {
        DB db = new DB();
        ResultSet daten = db.executeQuery("SELECT Pfad, Trennzeichen FROM einlesen");

        if (daten.first()){
            this.Pfad = daten.getString("Pfad");
            this.Trennzeichen = daten.getString("Trennzeichen");
        }
    }

    public Einlesen(String Pfad, String Trennzeichen) throws SQLException {
        Pfad = Pfad.replace("\\", "\\\\");
        this.Pfad = Pfad;
        this.Trennzeichen = Trennzeichen;

        DB db = new DB();
        ResultSet daten = db.executeQuery("SELECT Pfad, Trennzeichen FROM einlesen");
        if (!daten.first()){
            db.executeUpdate("INSERT INTO einlesen (Pfad, Trennzeichen) VALUES ('" + Pfad + "', '" + Trennzeichen + "')");
        } else {
            db.executeUpdate("UPDATE einlesen SET Pfad = '" + Pfad + "', Trennzeichen = '" + Trennzeichen + "'");
        }
        db.close();
    }

    public String getPfad() {
        return Pfad;
    }

    public String getTrennzeichen() {
        return Trennzeichen;
    }
}
