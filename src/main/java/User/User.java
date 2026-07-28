package User;

import Helper.Status;
import db.DB;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;

public class User {
    int Id;
    String Vorname;
    String Nachname;
    String Geburtsdatum;
    String DatumSeit;
    String Email;

    public User(DB db, int Id) {
        try {
            ResultSet benutzer = db.executeQuery("SELECT Id, Vorname, Nachname, Geburtsdatum, DatumSeit, Email FROM user WHERE id = '"
                    + Id + "'");

            if (!benutzer.first()){
                return;
            } else {
                benutzer.first();
            }

            this.Vorname = benutzer.getNString("Vorname");
            this.Nachname = benutzer.getNString("Nachname");
            this.Geburtsdatum = benutzer.getNString("Geburtsdatum");
            this.DatumSeit = benutzer.getNString("DatumSeit");
            this.Email = benutzer.getNString("Email");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public User(DB db, String Email) {
        try {
            ResultSet benutzer = db.executeQuery("SELECT Id, Vorname, Nachname, Geburtsdatum, DatumSeit, Email FROM user WHERE Email = '" + Email + "'");

            if (!benutzer.first()){
                return;
            } else {
                benutzer.first();
            }

            this.Id = benutzer.getInt("Id");
            this.Vorname = benutzer.getNString("Vorname");
            this.Nachname = benutzer.getNString("Nachname");
            this.Geburtsdatum = benutzer.getNString("Geburtsdatum");
            this.DatumSeit = benutzer.getNString("DatumSeit");
            this.Email = benutzer.getNString("Email");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public User(String Vorname, String Nachname, String Geburtsdatum, String DatumSeit, String Email) throws SQLException {
        this.Vorname = Vorname;
        this.Nachname = Nachname;
        this.Geburtsdatum = Geburtsdatum;
        this.DatumSeit = DatumSeit;
        this.Email = Email;
    }

    public int getId() {
        return Id;
    }

    public String getVorname() {
        return Vorname;
    }

    public String getNachname() {
        return Nachname;
    }

    public String getGeburtsdatum() {
        return Geburtsdatum;
    }

    public String getDatumSeit() {
        return DatumSeit;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public void setNachname(String nachname) {
        Nachname = nachname;
    }

    public void setVorname(String vorname) {
        Vorname = vorname;
    }

    public Status validiereEmail(DB db, Status status){
        if (!Email.matches("^[\\p{L}0-9!#$%&'*+/=?^_`{|}~.-]+@[\\p{L}0-9_-]+(?:\\.[\\p{L}0-9_-]+)+$")) {
            status.setStatuscode(400);
            status.addErrorMessage("Ungültige E-Mail-Adresse: " + Email);
            return status;
        }

        try {
            ResultSet email = db.executeQuery("SELECT Id FROM user WHERE Email = '" + Email + "'");
            if (email.first()) {
                status.setStatuscode(400);
                status.addErrorMessage("E-Mail-Adresse bereits vorhanden: " + Email);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return status;
    }

    public void standardtisiereEmail(){
        // für Dublettenprüfung
        Email = Email.toLowerCase();

        // umlaute sind in E-Mail-Adressen schwierig
        Email.replace("ä", "ae");
        Email.replace("ö", "oe");
        Email.replace("ü", "ue");
        Email.replace("ß", "ss");
        Email.replace("Ä", "Ae");
        Email.replace("Ö", "Oe");
        Email.replace("Ü", "Ue");
    }

    public Status pruefeDublikat(DB db, Status status){
        try {
            ResultSet benutzer = db.executeQuery("SELECT Id FROM user WHERE Vorname = '" + Vorname
                    + "' AND Nachname = '" + Nachname
                    + "' AND (Geburtsdatum = '" + Geburtsdatum + "' OR Geburtsdatum = '0000-00-00')"
                    + " AND DatumSeit = '" + DatumSeit
                    + "' AND Email = '" + Email + "'");
            if (benutzer.first()) {
                status.setStatuscode(400);
                status.addErrorMessage("Benutzer bereits vorhanden: " + Vorname + " " + Nachname);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return status;
    }

    public Status sendToDatabase(DB db, Status status){
        try {
            if (this.Id == 0){
                db.executeUpdate("INSERT INTO user (Vorname, Nachname, Geburtsdatum, DatumSeit, Email) VALUES ('"
                        + Vorname + "', '"
                        + Nachname + "', '"
                        + Geburtsdatum + "', '"
                        + DatumSeit + "', '"
                        + Email + "')");
                ResultSet benutzer = db.executeQuery("SELECT LAST_INSERT_ID() AS Id");
                if (benutzer.first()) {
                    this.Id = benutzer.getInt("Id");
                } else {
                    status.setStatuscode(400);
                    status.addErrorMessage("Fehler beim Abrufen der Benutzer-ID");
                }
            } else {
                db.executeUpdate("UPDATE user SET Vorname = '" + Vorname
                        + "', Nachname = '" + Nachname
                        + "', Geburtsdatum = '" + Geburtsdatum
                        + "', DatumSeit = '" + DatumSeit
                        + "', Email = '" + Email
                        + "' WHERE Id = " + Id);
            }
        } catch (SQLException e) {
            status.setStatuscode(500);
            status.addErrorMessage("Fehler beim Speichern des Benutzers: " + e.getMessage());
        }
        return status;
    }

    public void setGeburtsdatum(String geburtsdatum) {
        Geburtsdatum = geburtsdatum;
    }

    public void setDatumSeit(String datumSeit){
        DatumSeit = datumSeit;
    }

    public static ResultSet getAllUser(DB db){
        try {
            return db.executeQuery("SELECT * FROM user");
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
