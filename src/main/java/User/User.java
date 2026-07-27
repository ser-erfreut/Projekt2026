package User;

import db.DB;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class User {
    int Id;
    String Vorname;
    String Nachname;
    String Geburtsdatum;
    String DatumSeit;
    String Email;

    public User(int Id) throws SQLException {
        DB db = new DB();
        ResultSet benutzer = db.executeQuery("SELECT Id, Vorname, Nachname, Geburtsdatum, DatumSeit, Email FROM user WHERE id = '"
            + Id + "'");
        db.close();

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
    }

    public User(String Vorname, String Nachname, String Geburtsdatum, String DatumSeit, String Email) throws SQLException {
        this.Vorname = Vorname;
        this.Nachname = Nachname;
        this.Geburtsdatum = Geburtsdatum;
        this.DatumSeit = DatumSeit;
        this.Email = Email;

        DB db = new DB();
        ResultSet benutzer = db.executeQuery("SELECT Id FROM user WHERE Vorname = '"
                + Vorname
                + "' AND Nachname = '" + Nachname
                + "' AND Geburtsdatum = '" + Geburtsdatum
                + "' AND DatumSeit = '" + DatumSeit
                + "' AND eMail = '" + Email + "'");

        if (!benutzer.first()){
            if (DatumSeit.isEmpty()){
                DatumSeit = String.valueOf(LocalDate.now());
            }

            db.executeUpdate("INSERT INTO user (Vorname, Nachname, Geburtsdatum, DatumSeit, eMail) VALUES ('"
                    + Vorname + "', '"
                    + Nachname + "', '"
                    + Geburtsdatum + "', '"
                    + DatumSeit + "', '"
                    + Email + "')");

            benutzer = db.executeQuery("SELECT LAST_INSERT_ID() AS Id");
            benutzer.first();
        }
        db.close();

        this.Id = benutzer.getInt("id");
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
}
