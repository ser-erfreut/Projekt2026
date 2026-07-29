package User;

import Helper.Datum;
import Helper.Status;
import javafx.scene.control.Alert;

public class UserHelper {

    public static String createSqlQuery(String auswahl, String datumAb, String inputField) {
        String sqlQuery = "";
        switch(auswahl) {
            case "Kunden mit meisten Umsatz":
                sqlQuery = "SELECT u.Id, u.Vorname, u.Nachname, SUM(b.Betrag) AS Gesamtumsatz " +
                        "FROM user u " +
                        "JOIN Adressen A ON u.id = a.userId " +
                        "JOIN Bestellungen b ON a.id = b.adressId " +
                        "GROUP BY u.Id " +
                        "ORDER BY Gesamtumsatz DESC;";
                break;
            case "Kundenumsatz nach Eintritt":
                Status status = Datum.pruefeDatum(new Status(),datumAb);
                if (status.getStatuscode() == 400){
                    return "";
                }

                sqlQuery = "SELECT u.Id, u.Vorname, u.Nachname, SUM(b.Betrag) AS Gesamtumsatz " +
                        "FROM user u " +
                        "JOIN Adressen A ON u.id = a.userId " +
                        "JOIN Bestellungen b ON a.id = b.adressId " +
                        "WHERE u.DatumSeit >= '" + datumAb + "' " +
                        "GROUP BY u.Id " +
                        "ORDER BY Gesamtumsatz DESC;";
                break;
            case "Custom Query":
                sqlQuery = inputField;
                break;
        }

        return sqlQuery;
    }
}
