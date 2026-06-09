package com.store.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert.AlertType;

import java.util.Optional;

public final class Dialogs {

    private Dialogs() {}

    public static void info(String header, String content) {
        show(AlertType.INFORMATION, "Информация", header, content);
    }

    public static void warn(String header, String content) {
        show(AlertType.WARNING, "Предупреждение", header, content);
    }

    public static void error(String header, String content) {
        show(AlertType.ERROR, "Ошибка", header, content);
    }

    public static boolean confirm(String header, String content) {
        Alert a = new Alert(AlertType.CONFIRMATION, content, ButtonType.OK, ButtonType.CANCEL);
        a.setTitle("Подтверждение");
        a.setHeaderText(header);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }

    private static void show(AlertType type, String title, String header, String content) {
        Alert a = new Alert(type, content, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(header);
        a.showAndWait();
    }
}
