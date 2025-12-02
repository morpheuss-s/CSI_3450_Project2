module com.example.cs_3450_actualproject {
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

    // For JDBC
    requires java.sql;

    opens com.example.cs_3450_actualproject to javafx.fxml;
    exports com.example.cs_3450_actualproject;
}
