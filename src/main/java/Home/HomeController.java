package Home;

import Einlesen.Einlesen;
import Einlesen.EinlesenApplication;
import Einlesen.EinlesenController;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.lang.classfile.Label;

public class HomeController {
    public void onEinlesenButtonClick(ActionEvent actionEvent) throws IOException {
        new EinlesenApplication().createWindow();
    }
}
