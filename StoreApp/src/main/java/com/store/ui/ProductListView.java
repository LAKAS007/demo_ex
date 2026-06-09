package com.store.ui;

import com.store.db.ProductDao;
import com.store.db.RefDao;
import com.store.model.Product;
import com.store.model.Ref;
import com.store.model.User;
import com.store.util.Dialogs;
import com.store.util.Images;
import com.store.util.Session;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Comparator;
import java.util.List;

public class ProductListView {

    private final Stage stage;
    private ObservableList<Product> source = FXCollections.observableArrayList();
    private FilteredList<Product> filtered;
    private SortedList<Product> sorted;
    private ListView<Product> listView;

    private static final String SORT_DEFAULT = "По умолчанию";
    private static final String SORT_QTY_ASC = "Кол-во на складе ↑";
    private static final String SORT_QTY_DESC = "Кол-во на складе ↓";
    private static final String SORT_PRICE_ASC = "Цена ↑";
    private static final String SORT_PRICE_DESC = "Цена ↓";
    private static final String SORT_DISC_ASC = "Скидка ↑";
    private static final String SORT_DISC_DESC = "Скидка ↓";

    public ProductListView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        User user = Session.getCurrentUser();
        boolean isGuestOrClient = user == null || user.isClient();
        boolean isAdmin = user != null && user.isAdmin();
        boolean canFilter = user != null && (user.isManager() || user.isAdmin());

        Label title = new Label("Список товаров");
        title.getStyleClass().add("title-label");

        Label userLabel = new Label(user == null ? "Гость" : user.getFullName());
        userLabel.getStyleClass().add("label");

        Button logout = new Button("Выйти");
        logout.getStyleClass().add("secondary-button");
        logout.setOnAction(e -> {
            Session.clear();
            new LoginView(stage).show();
        });

        Button ordersBtn = new Button("Заказы");
        ordersBtn.getStyleClass().add("secondary-button");
        ordersBtn.setOnAction(e -> new OrderListView(stage).show());

        Button addBtn = new Button("Добавить товар");
        addBtn.setOnAction(e -> openEditor(null));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        Label brand = new Label("Строймаркет");
        brand.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        header.getChildren().addAll(brand, spacer, userLabel, ordersBtn, logout);
        if (user == null) header.getChildren().removeAll(ordersBtn);
        if (user != null && user.isClient()) header.getChildren().removeAll(ordersBtn);

        TextField search = new TextField();
        search.setPromptText("Поиск...");
        search.setPrefWidth(260);

        ComboBox<Ref> manufacturerFilter = new ComboBox<>();
        Ref allManufacturers = new Ref(-1, "Все производители");
        manufacturerFilter.getItems().add(allManufacturers);
        manufacturerFilter.getItems().addAll(new RefDao().manufacturers());
        manufacturerFilter.setValue(allManufacturers);

        ComboBox<String> sortBox = new ComboBox<>();
        sortBox.getItems().addAll(SORT_DEFAULT, SORT_QTY_ASC, SORT_QTY_DESC,
                                  SORT_PRICE_ASC, SORT_PRICE_DESC,
                                  SORT_DISC_ASC, SORT_DISC_DESC);
        sortBox.setValue(SORT_DEFAULT);

        HBox tools = new HBox(10);
        tools.setAlignment(Pos.CENTER_LEFT);
        tools.setPadding(new Insets(10));
        if (canFilter) {
            tools.getChildren().addAll(new Label("Поиск:"), search,
                                        new Label("Производитель:"), manufacturerFilter,
                                        new Label("Сортировка:"), sortBox);
        }
        if (isAdmin) {
            Region s2 = new Region();
            HBox.setHgrow(s2, Priority.ALWAYS);
            tools.getChildren().addAll(s2, addBtn);
        }

        listView = new ListView<>();
        listView.setCellFactory(lv -> new ProductCell(this::openEditor, isAdmin));

        reload();

        filtered = new FilteredList<>(source, p -> true);
        sorted = new SortedList<>(filtered);
        listView.setItems(sorted);

        Runnable applyFilter = () -> {
            String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
            Ref mf = manufacturerFilter.getValue();
            filtered.setPredicate(p -> {
                boolean ok = true;
                if (mf != null && mf.getId() != -1) {
                    ok = p.getManufacturerId() == mf.getId();
                }
                if (ok && !q.isEmpty()) {
                    ok = contains(p.getName(), q)
                       || contains(p.getDescription(), q)
                       || contains(p.getCategoryName(), q)
                       || contains(p.getManufacturerName(), q)
                       || contains(p.getSupplierName(), q)
                       || contains(p.getUnitName(), q);
                }
                return ok;
            });
        };

        Runnable applySort = () -> {
            String s = sortBox.getValue();
            Comparator<Product> cmp = switch (s) {
                case SORT_QTY_ASC   -> Comparator.comparingInt(Product::getStockQty);
                case SORT_QTY_DESC  -> Comparator.comparingInt(Product::getStockQty).reversed();
                case SORT_PRICE_ASC -> Comparator.comparingDouble(Product::getPrice);
                case SORT_PRICE_DESC-> Comparator.comparingDouble(Product::getPrice).reversed();
                case SORT_DISC_ASC  -> Comparator.comparingInt(Product::getDiscount);
                case SORT_DISC_DESC -> Comparator.comparingInt(Product::getDiscount).reversed();
                default             -> Comparator.comparingInt(Product::getId);
            };
            sorted.setComparator(cmp);
        };

        search.textProperty().addListener((o, a, b) -> applyFilter.run());
        manufacturerFilter.valueProperty().addListener((o, a, b) -> applyFilter.run());
        sortBox.valueProperty().addListener((o, a, b) -> applySort.run());

        VBox root = new VBox(header, tools, listView);
        VBox.setVgrow(listView, Priority.ALWAYS);

        Scene scene = new Scene(root, 980, 640);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("Список товаров — Строймаркет");
        stage.setScene(scene);
    }

    private static boolean contains(String hay, String q) {
        return hay != null && hay.toLowerCase().contains(q);
    }

    void reload() {
        try {
            List<Product> data = new ProductDao().findAll();
            source.setAll(data);
        } catch (Exception ex) {
            Dialogs.error("Ошибка БД", ex.getMessage());
        }
    }

    private void openEditor(Product p) {
        if (Session.isEditorOpen()) {
            Dialogs.warn("Окно уже открыто",
                "Закройте текущее окно редактирования, прежде чем открыть другое.");
            return;
        }
        if (Session.getCurrentUser() == null || !Session.getCurrentUser().isAdmin()) {
            return;
        }
        Session.setEditorOpen(true);
        ProductEditView edit = new ProductEditView(p, this::reload);
        edit.show();
    }

    private static class ProductCell extends ListCell<Product> {
        private final java.util.function.Consumer<Product> onEdit;
        private final boolean adminMode;

        ProductCell(java.util.function.Consumer<Product> onEdit, boolean adminMode) {
            this.onEdit = onEdit;
            this.adminMode = adminMode;
        }

        @Override
        protected void updateItem(Product p, boolean empty) {
            super.updateItem(p, empty);
            if (empty || p == null) {
                setGraphic(null);
                setText(null);
                getStyleClass().removeAll("product-card-discount", "product-card-outofstock");
                return;
            }

            ImageView photo = new ImageView(Images.loadOrPlaceholder(p.getImagePath()));
            photo.setFitWidth(Images.W / 2.0);
            photo.setFitHeight(Images.H / 2.0);
            photo.setPreserveRatio(true);

            Label titleLbl = new Label(p.getCategoryName() + " | " + p.getName());
            titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

            VBox info = new VBox(3);
            info.getChildren().addAll(
                titleLbl,
                new Label("Описание: " + safe(p.getDescription())),
                new Label("Производитель: " + safe(p.getManufacturerName())),
                new Label("Поставщик: " + safe(p.getSupplierName())),
                buildPriceRow(p),
                new Label("Единица измерения: " + safe(p.getUnitName())),
                new Label("Количество на складе: " + p.getStockQty())
            );

            Label discount = new Label(p.getDiscount() + "%");
            discount.getStyleClass().add("discount-badge");
            VBox discountBox = new VBox(new Label("Действующая\nскидка"), discount);
            discountBox.setAlignment(Pos.CENTER);
            discountBox.setMinWidth(120);

            Region grow = new Region();
            HBox.setHgrow(grow, Priority.ALWAYS);

            HBox card = new HBox(15, photo, info, grow, discountBox);
            card.setAlignment(Pos.CENTER_LEFT);
            card.getStyleClass().add("product-card");
            card.setPadding(new Insets(10));

            card.getStyleClass().removeAll("product-card-discount", "product-card-outofstock");
            if (p.getStockQty() == 0) {
                card.getStyleClass().add("product-card-outofstock");
            } else if (p.getDiscount() > 12) {
                card.getStyleClass().add("product-card-discount");
            }

            if (adminMode) {
                card.setOnMouseClicked(e -> {
                    if (e.getClickCount() >= 1) onEdit.accept(p);
                });
            }

            setText(null);
            setGraphic(card);
        }

        private static HBox buildPriceRow(Product p) {
            HBox box = new HBox(8);
            box.setAlignment(Pos.CENTER_LEFT);
            box.getChildren().add(new Label("Цена:"));
            if (p.getDiscount() > 0) {
                Label oldPrice = new Label(String.format("%.2f ₽", p.getPrice()));
                oldPrice.getStyleClass().add("price-old");
                Label newPrice = new Label(String.format("%.2f ₽", p.getFinalPrice()));
                newPrice.getStyleClass().add("price-new");
                box.getChildren().addAll(oldPrice, newPrice);
            } else {
                Label price = new Label(String.format("%.2f ₽", p.getPrice()));
                price.getStyleClass().add("price-new");
                box.getChildren().add(price);
            }
            return box;
        }

        private static String safe(String v) { return v == null ? "—" : v; }
    }
}
