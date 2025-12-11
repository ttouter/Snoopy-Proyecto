module com.example.concursorobotica {
    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;

    // Java estándar
    requires java.sql;
    requires java.desktop;

    // Controles y UI
    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;

    // Base de datos
    requires mysql.connector.j;

    // Seguridad - BCrypt - ¡IMPORTANTE: usa jbcrypt, NO org.mindrot.jbcrypt!
    requires jbcrypt;

    // PDF
    requires aspose.pdf;

    // JSON para reportes
    requires com.google.gson;

    // Logging
    requires org.slf4j;

    // Abre los paquetes para FXML y reflexión
    opens com.example.concursorobotica to javafx.fxml;

    // Exporta el paquete principal
    exports com.example.concursorobotica;
    exports com.example.concursorobotica.util;
    opens com.example.concursorobotica.util to javafx.fxml;
    exports com.example.concursorobotica.model;
    opens com.example.concursorobotica.model to javafx.fxml;

    // Si necesitas controllers, verifica que existe primero
    // opens com.example.concursorobotica.controllers to javafx.fxml;
    // exports com.example.concursorobotica.controllers;

    // Si NO tienes paquete models, ELIMINA esta línea:
    // opens com.example.concursorobotica.models to javafx.base;
}