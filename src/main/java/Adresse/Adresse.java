package Adresse;

import Helper.Status;
import User.User;
import db.DB;
import org.jetbrains.annotations.NotNull;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Adresse {
    int Id;
    User user;
    String Strasse;
    String Hausnummer;
    String PLZ;
    String Ort;

    public Adresse(DB db, int id) {
        try {
            ResultSet adresse = db.executeQuery("SELECT * FROM adressen WHERE Id = " + id);
            if (!adresse.first()){
                return;
            }

            this.Id = adresse.getInt("Id");
            int userId = adresse.getInt("UserId");
            this.user = new User(db, userId);
            this.Strasse = adresse.getString("Strasse");
            this.Hausnummer = adresse.getString("Hausnummer");
            this.PLZ = adresse.getString("PLZ");
            this.Ort = adresse.getString("Ort");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Adresse(DB db, User user, String Strasse, String Hausnummer, String PLZ, String Ort) {
        this.user = user;
        this.Strasse = Strasse;
        this.Hausnummer = Hausnummer;
        this.PLZ = PLZ;
        this.Ort = Ort;

        try {
            ResultSet adresse = db.executeQuery("SELECT Id FROM adressen WHERE UserId = "+ user.getId()
                    + " AND Strasse = '" + Strasse
                    + "' AND Hausnummer = '" + Hausnummer
                    + "' AND PLZ = '" + PLZ
                    + "' AND Ort = '" + Ort + "'");
            if (adresse.first()) {
                this.Id = adresse.getInt("Id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Adresse(User user, String Strasse, String Hausnummer, String PLZ, String Ort) {
        this.user = user;
        this.Strasse = Strasse;
        this.Hausnummer = Hausnummer;
        this.PLZ = PLZ;
        this.Ort = Ort;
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

    public Status pruefeDublikat(DB db, Status status) {
        try {
            ResultSet adresse = db.executeQuery("SELECT * FROM adressen WHERE UserId = " + user.getId()
                    + " AND Strasse = '" + Strasse
                    + "' AND Hausnummer = '" + Hausnummer
                    + "' AND PLZ = '" + PLZ
                    + "' AND Ort = '" + Ort + "'");
            if (adresse.first()) {
                status.setStatuscode(400);
                status.addErrorMessage("Adresse existiert bereits für diesen Benutzer");
            }
        } catch (SQLException e) {
            status.setStatuscode(500);
            status.addErrorMessage("Fehler beim Überprüfen auf Duplikate: " + e.getMessage());
            e.printStackTrace();
        }

        return status;
    }

    public Status sendToDatabase(DB db, Status status){
        pruefeWerte(status);
        if (!status.getErrorMessages().isEmpty()) {
            return status;
        }

        try {
            if (this.Id == 0) {
                db.executeUpdate("INSERT INTO adressen (UserId, Strasse, Hausnummer, PLZ, Ort) VALUES ("
                        + user.getId() + ", '"
                        + Strasse + "', '"
                        + Hausnummer + "', '"
                        + PLZ + "', '"
                        + Ort + "')");

                ResultSet adresse = db.executeQuery("SELECT LAST_INSERT_ID() AS Id");
                if (adresse.first()) {
                    this.Id = adresse.getInt("Id");
                } else {
                    status.setStatuscode(400);
                    status.addErrorMessage("Fehler beim Abrufen der Adresse-ID");
                }
            } else {
                db.executeUpdate("UPDATE adressen SET "
                        + "UserId = " + user.getId() + ", "
                        + "Strasse = '" + Strasse + "', "
                        + "Hausnummer = '" + Hausnummer + "', "
                        + "PLZ = '" + PLZ + "', "
                        + "Ort = '" + Ort + "' "
                        + "WHERE Id = " + Id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Status(500, "Fehler beim Speichern der Adresse");
        }
        return new Status(200, "Adresse erfolgreich gespeichert");
    }

    @NotNull
    private Status pruefeWerte(Status status) {
        if (this.Strasse == null || this.Strasse.trim().isEmpty()) {
            status.addErrorMessage("Strasse ist erforderlich");
        }
        if (this.Hausnummer == null || this.Hausnummer.trim().isEmpty()) {
            status.addErrorMessage("Hausnummer ist erforderlich");
        }
        if (this.PLZ == null || this.PLZ.trim().isEmpty()) {
            status.addErrorMessage("PLZ ist erforderlich");
        }
        if (this.Ort == null || this.Ort.trim().isEmpty()) {
            status.addErrorMessage("Ort ist erforderlich");
        }
        return status;
    }

    public static ResultSet getAllAdressen(DB db) {
        try {
            return db.executeQuery("SELECT * FROM adressen");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
