module cl.motorfix {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    // El driver de MySQL se registra solo (ServiceLoader). Si al ejecutar aparece "No suitable driver",
    // agrega aqui: requires mysql.connector.j;  (IntelliJ sugiere el nombre exacto del modulo)

    exports cl.motorfix;
    exports cl.motorfix.model;
    exports cl.motorfix.dao;
    exports cl.motorfix.repository;
    exports cl.motorfix.exception;
    exports cl.motorfix.util;
    exports cl.motorfix.controller;

    // JavaFX necesita reflexion para inyectar los campos @FXML y llamar a los manejadores de eventos
    opens cl.motorfix.controller to javafx.fxml;
}
