package User;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class UserApplication extends javafx.application.Application {
    public void createWindow() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(UserApplication.class.getResource("user-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 605, 405);
        Stage stage = new Stage();
        stage.setTitle("Benutzer");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        createWindow();
    }
}