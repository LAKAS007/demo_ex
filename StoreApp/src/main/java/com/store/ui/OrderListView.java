package com.store.ui;

import com.store.db.OrderDao;
import com.store.util.Session;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OrderListView {

    private final Stage stage;

    public OrderListView(Stage stage) { this.stage = stage; }

    public void show() {
        Label title = new Label("Заказы");
        title.getStyleClass().add("title-label");
        title.setStyle("-fx-text-fill: white;");

        Label userLabel = new Label(Session.getCurrentUser() == null
            ? "Гость" : Session.getCurrentUser().getFullName());

        Button back = new Button("Назад к товарам");
        back.getStyleClass().add("secondary-button");
        back.setOnAction(e -> new ProductListView(stage).show());

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        HBox header = new HBox(10, title, grow, userLabel, back);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10, 16, 10, 16));

        TableView<OrderDao.OrderRow> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(new OrderDao().findAll()));

        TableColumn<OrderDao.OrderRow, Number>  cId    = col("№",         "id");
        TableColumn<OrderDao.OrderRow, String>  cUser  = col("Клиент",    "userName");
        TableColumn<OrderDao.OrderRow, String>  cDate  = col("Создан",    "createdAt");
        TableColumn<OrderDao.OrderRow, String>  cStat  = col("Статус",    "status");
        TableColumn<OrderDao.OrderRow, Number>  cQty   = col("Позиций",   "itemsCount");

        cId.setPrefWidth(60);
        cUser.setPrefWidth(240);
        cDate.setPrefWidth(180);
        cStat.setPrefWidth(120);
        cQty.setPrefWidth(100);

        table.getColumns().setAll(java.util.List.of(cId, cUser, cDate, cStat, cQty));

        VBox root = new VBox(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        Scene scene = new Scene(root, 800, 540);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("Заказы — Строймаркет");
        stage.setScene(scene);
    }

    private static <S, T> TableColumn<S, T> col(String name, String prop) {
        TableColumn<S, T> c = new TableColumn<>(name);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }
}
