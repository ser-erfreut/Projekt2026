package Adresse;

import User.User;
import db.DB;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Adresse {
    int Id;
    User user;
    String Strasse;
    String Hausnummer;
    String PLZ;
    String Ort;

    public Adresse(int id) throws SQLException {
        DB db = new DB();
        ResultSet adresse = db.executeQuery("SELECT * FROM adressen WHERE Id = " + id);
        if (!adresse.first()){
            return;
        }
        db.close();

        this.Id = adresse.getInt("Id");
        int userId = adresse.getInt("UserId");
        this.user = new User(userId);
        this.Strasse = adresse.getString("Strasse");
        this.Hausnummer = adresse.getString("Hausnummer");
        this.PLZ = adresse.getString("PLZ");
        this.Ort = adresse.getString("Ort");
    }

    public Adresse(User user, String Strasse, String Hausnummer, String PLZ, String Ort) throws SQLException {
        this.user = user;
        this.Strasse = Strasse;
        this.Hausnummer = Hausnummer;
        this.PLZ = PLZ;
        this.Ort = Ort;

        DB db = new DB();
        ResultSet adresse = db.executeQuery("SELECT Id FROM adressen WHERE UserId = " + user.getId()
                + " AND Strasse = '" + Strasse
                + "' AND Hausnummer = '" + Hausnummer
                + "' AND PLZ = '" + PLZ
                + "' AND Ort = '" + Ort + "'");

        if (!adresse.first()) {
            db.executeUpdate("INSERT INTO adressen (UserId, Strasse, Hausnummer, PLZ, Ort) VALUES ("
                    + user.getId() + ", '"
                    + Strasse + "', '"
                    + Hausnummer + "', '"
                    + PLZ + "', '"
                    + Ort + "')");

            adresse = db.executeQuery("SELECT LAST_INSERT_ID() AS Id");
        }
        db.close();

        this.Id = adresse.getInt("Id");
    }

    public int getId() {
        return Id;
    }

    public String getHausnummer() {
        return Hausnummer;
    }

    public User getUser(){
        return this.user;
    }

    public String getOrt() {
        return Ort;
    }

    public String getPLZ() {
        return PLZ;
    }

    public String getStrasse(){
        return Strasse;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setHausnummer(String hausnummer) {
        Hausnummer = hausnummer;
    }

    public void setOrt(String ort) {
        Ort = ort;
    }

    public void setPLZ(String PLZ) {
        this.PLZ = PLZ;
    }

    public void setStrasse(String strasse) {
        Strasse = strasse;
    }

    public void updateDatabase(){

    }
}
