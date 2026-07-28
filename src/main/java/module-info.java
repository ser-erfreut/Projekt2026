module com.example.projektschule2026fx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.desktop;
    requires java.sql;
    requires annotations;
    requires org.checkerframework.checker.qual;

    opens com.example.projektschule2026fx to javafx.fxml;
    exports com.example.projektschule2026fx;
    exports Home;
    opens Home to javafx.fxml;
    exports Einlesen;
    opens Einlesen to javafx.fxml;
    exports Bestellung;
    opens Bestellung to javafx.fxml;
    exports User;
    opens User to javafx.fxml;

}