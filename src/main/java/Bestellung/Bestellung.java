package Bestellung;

import Adresse.Adresse;
import Helper.Status;
import db.DB;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Bestellung {
    int Id;
    Adresse Adresse;
    String Datum;
    double Betrag;

    public Bestellung(Adresse adresse, String Datum, double Betrag) {
        this.Adresse = adresse;
        this.Datum = Datum;
        this.Betrag = Betrag;
    }

    public Bestellung(DB db, int id)  {
        try {
            ResultSet bestellung = db.executeQuery("SELECT Id, adressId, datum, betrag FROM bestellungen WHERE id =" + id);
            if (!bestellung.first()){
                return;
            } else {
                bestellung.first();
            }

            this.Id = bestellung.getInt("Id");
            this.Adresse = new Adresse(db, bestellung.getInt("adressId"));
            this.Betrag = bestellung.getDouble("betrag");
            this.Datum = bestellung.getString("datum");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Adresse getAdresse(){
        return this.Adresse;
    }

    public int getId() {
        return Id;
    }

    public double getBetrag() {
        return Betrag;
    }

    public String getDatum() {
        return Datum;
    }

    public void setBetrag(double betrag) {
        Betrag = betrag;
    }
    public void setDatum(String datum) {
        Datum = datum;
    }

    public void setAdresse(Adresse adresse) {
        this.Adresse = adresse;
    }

    public Status sendToDatabase(DB db, Status status){
        pruefeWerte(status);
        if (!status.getErrorMessages().isEmpty()) {
            return status;
        }

        try {
            if (this.Id == 0) {
                db.executeUpdate("INSERT INTO bestellungen (adressId, datum, betrag) VALUES ('"
                        + this.Adresse.getId() + "', '"
                        + this.Datum + "', '"
                        + this.Betrag + "')");
                ResultSet rs = db.executeQuery("SELECT LAST_INSERT_ID() AS last_id");

                if (rs.first()) {
                    this.Id = rs.getInt("last_id");
                }
            } else {
                db.executeUpdate("UPDATE bestellungen SET adressId = '" + this.Adresse.getId()
                        + "', datum = '" + this.Datum
                        + "', betrag = '" + this.Betrag
                        + "' WHERE id = " + this.Id);
            }
        } catch (SQLException e) {
            status.setStatuscode(500);
            status.addErrorMessage("Fehler beim Speichern der Bestellung.");
        }

        return status;
    }

    public Status pruefeWerte(Status status) {
        if (this.Datum == null || this.Datum.trim().isEmpty()) {
            status.setStatuscode(400);
            status.addErrorMessage("Datum ist nicht gültig.");
        }
        if (this.Betrag <= 0) {
            status.setStatuscode(400);
            status.addErrorMessage("Betrag ist nicht gültig.");
        }

        if (this.Adresse.getId() <= 0) {
            status.setStatuscode(400);
            status.addErrorMessage("Keine Adresse in der Bestellung hinterlegt.");
        }
        return status;
    }

    public static ResultSet getAllBestellungen(DB db){
        try {
            return db.executeQuery("SELECT * FROM bestellungen");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
