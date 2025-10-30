module app.mufflershopapp {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires java.xml;
    requires java.sql;

    opens app.mufflershopapp to javafx.fxml;
    exports app.mufflershopapp;
    exports app.mufflershopapp.controller;
    opens app.mufflershopapp.controller to javafx.fxml;
}