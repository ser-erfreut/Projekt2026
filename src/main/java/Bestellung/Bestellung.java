package Bestellung;

import Adresse.Adresse;
import User.User;
import db.DB;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Bestellung {
    int Id;
    Adresse Adresse;
    String Datum;
    double Betrag;

    public Bestellung(Adresse adresse, String Datum, double Betrag) throws SQLException {
        this.Adresse = adresse;
        this.Datum = Datum;
        this.Betrag = Betrag;

        DB db = new DB();
        db.executeUpdate("INSERT INTO bestellungen (adressId, datum, betrag) VALUES ("
            + adresse.getId() + ", "
            + Datum + ", "
            + Betrag + ')');
        ResultSet bestellung = db.executeQuery("SELECT LAST_INSERT_ID() AS Id");
        db.close();

        this.Id = bestellung.getInt("Id");
    }

    public Bestellung(int id) throws SQLException {
        DB db = new DB();
        ResultSet bestellung = db.executeQuery("SELECT Id, adressId, datum, betrag FROM bestellungen WHERE id =" + id);
        db.close();
        if (!bestellung.first()){
            return;
        } else {
            bestellung.first();
        }

        this.Id = bestellung.getInt("Id");
        this.Adresse = new Adresse(bestellung.getInt("adressId"));
        this.Betrag = bestellung.getDouble("betrag");
        this.Datum = bestellung.getString("datum");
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
}
