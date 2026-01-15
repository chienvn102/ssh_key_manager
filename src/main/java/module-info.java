module com.sshmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;

    opens com.sshmanager to javafx.fxml;
    opens com.sshmanager.controller to javafx.fxml;
    opens com.sshmanager.model to javafx.base;

    exports com.sshmanager;
    exports com.sshmanager.controller;
    exports com.sshmanager.model;
    exports com.sshmanager.service;
}
