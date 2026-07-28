package Einlesen;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.util.ArrayList;

public class CSV {
    String pfad;
    String trennzeichen = "\\|";

    public CSV(String path,String trennzeichen) {
        this.pfad = path;
        this.trennzeichen = trennzeichen;
    }

    public CSV(String pfad) {
        this.pfad = pfad;
    }

    /**
     * Reads the file specified in "filePath" and returns a String-array with every
     * line of the file as an array entry. In any error cases
     * the array will be null.
     * @return File content or null if an error occurs.
     */
    public String[] readLinesFromFlatfile() {
        String[] data = null;

        String filePath = this.pfad;

        ArrayList<String> tmpData = new ArrayList<>();
        Path path = java.nio.file.Paths.get(filePath);
        try (BufferedReader brd =
                     Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = "";
            while((line = brd.readLine()) != null) {
                tmpData.add(line);
            }
            data = tmpData.toArray(new String[0]);
        } catch(Exception e) {
            System.out.println(e.getMessage());
        }
        return data;
    }

    public void writeLinesToFlatfile(ResultSet data) {
        Path path = java.nio.file.Paths.get(this.pfad);
        try (BufferedWriter bwr = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            while(data.next()) {
                for (int i = 0; i < data.getMetaData().getColumnCount(); i++) {
                    if (i > 0) {
                        bwr.write(this.trennzeichen);
                    }
                    bwr.write(data.getString(i + 1));
                }
                bwr.newLine();
            }
        } catch(Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
