module com.example.online_movie_app {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.media;    // for Media, MediaPlayer, MediaView
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires com.google.gson;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;

    // 👇 Now FXML + Gson can both access your classes
    opens com.example.online_movie_app to javafx.fxml, com.google.gson;

    exports com.example.online_movie_app;
}
