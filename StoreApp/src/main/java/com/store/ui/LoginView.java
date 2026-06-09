package com.store.ui;

import com.store.db.UserDao;
import com.store.model.User;
import com.store.util.Dialogs;
import com.store.util.Session;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private final Stage stage;

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        Label title = new Label("Строймаркет — вход в систему");
        title.getStyleClass().add("title-label");

        TextField loginField = new TextField();
        loginField.setPromptText("Логин");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Пароль");

        Button signIn = new Button("Войти");
        Button guest = new Button("Войти как гость");
        guest.getStyleClass().add("secondary-button");

        signIn.setDefaultButton(true);
        signIn.setOnAction(e -> handleLogin(loginField.getText(), passField.getText()));
        guest.setOnAction(e -> {
            Session.setCurrentUser(null);
            new ProductListView(stage).show();
        });

        HBox buttons = new HBox(10, signIn, guest);
        buttons.setAlignment(Pos.CENTER);

        VBox root = new VBox(12, title, new Label("Логин"), loginField,
                                  new Label("Пароль"), passField, buttons);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setPrefWidth(400);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("Авторизация");
        stage.setScene(scene);
        stage.show();
    }

    private void handleLogin(String login, String password) {
        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            Dialogs.warn("Пустые поля", "Введите логин и пароль.");
            return;
        }
        try {
            User u = new UserDao().authenticate(login.trim(), password);
            if (u == null) {
                Dialogs.error("Неверные данные", "Логин или пароль введены неправильно.");
                return;
            }
            Session.setCurrentUser(u);
            new ProductListView(stage).show();
        } catch (Exception ex) {
            Dialogs.error("Ошибка БД", ex.getMessage());
        }
    }
}
