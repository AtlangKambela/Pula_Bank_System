module com.pulabank.pula_bank_system {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires java.management;
    requires java.desktop;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    exports com.pulabank.pula_bank_system.ui to javafx.graphics;
    exports com.pulabank.pula_bank_system.enums;
    exports com.pulabank.pula_bank_system.domain;
    exports com.pulabank.pula_bank_system.controllers;
    exports com.pulabank.pula_bank_system.dao;
    exports com.pulabank.pula_bank_system.db;
    exports com.pulabank.pula_bank_system.interfaces;
    opens com.pulabank.pula_bank_system.ui to javafx.fxml;
}