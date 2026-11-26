module com.studiulindividualnr3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires mysql.connector.j;
    requires org.json;

    opens com.studiulindividualnr3 to javafx.fxml;
    exports com.studiulindividualnr3;
    exports com.studiulindividualnr3.model;
    exports com.studiulindividualnr3.controller;
}
