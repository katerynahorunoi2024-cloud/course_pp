module ua.lpnu.taxipark {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.core;
    requires java.mail;
    requires java.desktop;

    opens ua.lpnu.taxipark;
    opens ua.lpnu.taxipark.ui;
    opens ua.lpnu.taxipark.model;
    opens ua.lpnu.taxipark.service;
    opens ua.lpnu.taxipark.dao;
    opens ua.lpnu.taxipark.util;

    exports ua.lpnu.taxipark;
    exports ua.lpnu.taxipark.model;
    exports ua.lpnu.taxipark.dao;
    exports ua.lpnu.taxipark.service;
    exports ua.lpnu.taxipark.ui;
    exports ua.lpnu.taxipark.util;
}
