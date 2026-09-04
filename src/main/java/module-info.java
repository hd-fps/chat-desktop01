module com.example.chatdesktop01 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.net.http;
    requires org.json;
    requires jdk.jsobject;

    opens com.example.chatdesktop01 to javafx.fxml;
    opens com.example.chatdesktop01.controller to javafx.fxml;
    opens com.example.chatdesktop01.bridge to javafx.web;

    exports com.example.chatdesktop01;
    exports com.example.chatdesktop01.bridge;
    exports com.example.chatdesktop01.config;
    exports com.example.chatdesktop01.controller;
    exports com.example.chatdesktop01.model;
    exports com.example.chatdesktop01.service;
}