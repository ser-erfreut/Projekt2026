package Helper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Datum {
    private static final List<DateTimeFormatter> FORMATTER = List.of(
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("uuuu-M-d").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("uuuu.MM.dd").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("uuuu-MMMM-dd", Locale.GERMAN).withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("uuuu-MMM-dd", Locale.GERMAN).withResolverStyle(ResolverStyle.STRICT)
    );

    public static Status pruefeDatum(Status status, String datum) {
       normalisiereDatum(status, datum);
        return status;
    }

    public static String normalisiereDatum(Status status, String datum) {
        if (datum == null || datum.trim().isEmpty()) {
            status.setStatuscode(400);
            status.addErrorMessage("Datum darf nicht leer sein.");
            return null;
        }

        String wert = datum.trim();
        for (DateTimeFormatter formatter : FORMATTER) {
            try {
                LocalDate date = LocalDate.parse(wert, formatter);
                return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (Exception ignored) {
            }
        }

        status.setStatuscode(400);
        status.addErrorMessage("Ungültiges Datum: " + datum);
        return null;
    }

    public static int ermittleMonatUeberBezeichnung(String Bezeichnung){
        switch (Bezeichnung.toLowerCase()) {
            case "januar":
                return 1;
            case "februar":
                return 2;
            case "märz":
                return 3;
            case "april":
                return 4;
            case "mai":
                return 5;
            case "juni":
                return 6;
            case "juli":
                return 7;
            case "august":
                return 8;
            case "september":
                return 9;
            case "oktober":
                return 10;
            case "november":
                return 11;
            case "dezember":
                return 12;
            default:
                throw new IllegalArgumentException("Ungültige Monatsbezeichnung");
        }
    }

    public static int ermittleZahlZuWochentag(String Wochentag) {
        switch (Wochentag.toLowerCase()) {
            case "montag":
                return 0;
            case "dienstag":
                return 1;
            case "mittwoch":
                return 2;
            case "donnerstag":
                return 3;
            case "freitag":
                return 4;
            case "samstag":
                return 5;
            case "sonntag":
                return 6;
            default:
                throw new IllegalArgumentException("Ungültige Wochentagsbezeichnung");
        }
    }
}
