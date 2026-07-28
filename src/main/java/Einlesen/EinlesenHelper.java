package Einlesen;

import Adresse.Adresse;
import Bestellung.Bestellung;
import Helper.Datum;
import Helper.Status;
import User.User;
import db.DB;
import javafx.scene.control.TextArea;

import java.sql.SQLException;
import java.util.ArrayList;

public class EinlesenHelper {
    public static Status validateInput(Status status, String dateiPfad, String trennzeichen) {
        if (dateiPfad == null || dateiPfad.trim().isEmpty()) {
            status.addErrorMessage("Bitte geben Sie einen Dateipfad ein.");
            status.setStatuscode(400);
        }
        if (trennzeichen == null || trennzeichen.trim().isEmpty()) {
            status.addErrorMessage("Bitte geben Sie ein Trennzeichen ein.");
            status.setStatuscode(400);
        }

        return status;
    }

    public static void verarbeiteZeile(DB db, String line, String trennzeichen, TextArea textArea){
        Status status = new Status();
        String[] fields = line.split(trennzeichen);
        if (fields.length < 11) {
            textArea.appendText("Ungültige Zeile: " + line + "\n");
            return;
        }

        try {
            String Vorname = fields[0];
            String Nachname = fields[1];
            String Geburtsdatum = fields[2];
            String DatumSeit = fields[3];
            String Email = fields[4];

            User benutzer = new User(Vorname, Nachname, Geburtsdatum, DatumSeit, Email);
            benutzer.standardtisiereEmail();

            Datum.pruefeDatum(status, benutzer.getGeburtsdatum());
            if (status.getStatuscode() == 400) {
                for (String errorMessage : status.getErrorMessages()) {
                    textArea.appendText(errorMessage + " " + benutzer.getVorname() + " " + benutzer.getNachname());
                }

                textArea.appendText("Setze Datum auf 0000-00-00 \n");
                benutzer.setGeburtsdatum("0000-00-00");
                status.clear();
            }

            Datum.pruefeDatum(status, benutzer.getDatumSeit());
            if (status.getStatuscode() == 400) {
                for (String errorMessage : status.getErrorMessages()) {
                    textArea.appendText(errorMessage + " " + benutzer.getVorname() + " " + benutzer.getNachname());
                }

                textArea.appendText("Setze Datum auf 0000-00-00 \n");
                benutzer.setDatumSeit("0000-00-00");
                status.clear();
            }

            benutzer.pruefeDublikat(db, status);
            if (status.getStatuscode() == 400) {
                // Wenn Benutzer bereits exestiert, dann nur die Adresse und Bestellung hinzufügen
                benutzer = new User(db, Email);
                if (benutzer.getId() < 1) {
                    textArea.appendText("Benutzer wurde nicht gefunden: " + Email + " " + benutzer.getVorname() + " " + benutzer.getNachname() + "\n");
                    return;
                }
            } else {
                benutzer.validiereEmail(db, status);
                if (status.getStatuscode() == 400) {
                    for (String errorMessage : status.getErrorMessages()) {
                        textArea.appendText(errorMessage + " " + benutzer.getVorname() + " " + benutzer.getNachname() + "\n");
                    }
                    return;
                }

                benutzer.sendToDatabase(db, status);
                if (status.getStatuscode() == 400) {
                    for (String errorMessage : status.getErrorMessages()) {
                        textArea.appendText(errorMessage + "\n");
                    }
                    return;
                }
            }

            status.clear();
            String Strasse = fields[5];
            String Hausnummer = fields[6];
            String plz = fields[7];
            String Ort = fields[8];

            Adresse adresse = new Adresse(benutzer, Strasse, Hausnummer, plz, Ort);
            status = adresse.pruefeDublikat(db, status);
            if (status.getStatuscode() == 400) {
                adresse = new Adresse(db, benutzer, Strasse, Hausnummer, plz, Ort);
            } else {
                adresse.sendToDatabase(db, status);
                if (status.getStatuscode() == 400) {
                    for (String errorMessage : status.getErrorMessages()) {
                        textArea.appendText(errorMessage + "\n");
                    }
                    return;
                }
            }

            status.clear();
            double betrag = Double.parseDouble(fields[10].replace(",", "."));
            String datum = fields[9];
            Datum.pruefeDatum(status, datum);
            if (status.getStatuscode() == 400) {
                for (String errorMessage : status.getErrorMessages()) {
                    textArea.appendText("Bestellung: " + errorMessage + " " + datum + " " + benutzer.getVorname() + " " + benutzer.getNachname() + "\n");
                }
                return;
            }

            Bestellung bestellung = new Bestellung(adresse, datum, betrag);
            bestellung.sendToDatabase(db, status);
            if (status.getStatuscode() == 400) {
                for (String errorMessage : status.getErrorMessages()) {
                    textArea.appendText("Bestellung: " + errorMessage + " " + datum + " " + benutzer.getId() + " " + benutzer.getVorname() + " " + benutzer.getNachname() + "\n");
                }
            }
        } catch (SQLException e) {
            textArea.appendText("Fehler beim Verarbeiten der Zeile: " + line + " - " + e.getMessage() + "\n");
        }
    }
}
