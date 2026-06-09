package com.store.ui;

import com.store.db.ProductDao;
import com.store.db.RefDao;
import com.store.model.Product;
import com.store.model.Ref;
import com.store.util.Dialogs;
import com.store.util.Images;
import com.store.util.Session;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class ProductEditView {

    private final Product original;
    private final boolean isEdit;
    private final Runnable onSaved;
    private final Stage stage = new Stage();
    private String currentImagePath;

    public ProductEditView(Product p, Runnable onSaved) {
        this.original = p;
        this.isEdit = p != null;
        this.onSaved = onSaved;
        this.currentImagePath = p == null ? null : p.getImagePath();
    }

    public void show() {
        List<Ref> categories    = new RefDao().categories();
        List<Ref> manufacturers = new RefDao().manufacturers();
        List<Ref> suppliers     = new RefDao().suppliers();
        List<Ref> units         = new RefDao().units();

        Label title = new Label(isEdit ? "Редактирование товара" : "Новый товар");
        title.getStyleClass().add("title-label");

        TextField idField = new TextField();
        idField.setEditable(false);
        idField.setDisable(true);
        try {
            idField.setText(String.valueOf(isEdit ? original.getId() : new ProductDao().nextId()));
        } catch (Exception e) { idField.setText(""); }

        TextField nameField = new TextField(isEdit ? original.getName() : "");
        TextArea descField = new TextArea(isEdit ? original.getDescription() : "");
        descField.setPrefRowCount(3);

        ComboBox<Ref> categoryBox     = combo(categories,    isEdit ? original.getCategoryId()     : -1);
        ComboBox<Ref> manufacturerBox = combo(manufacturers, isEdit ? original.getManufacturerId() : -1);
        ComboBox<Ref> supplierBox     = combo(suppliers,     isEdit ? original.getSupplierId()     : -1);
        ComboBox<Ref> unitBox         = combo(units,         isEdit ? original.getUnitId()         : -1);

        TextField priceField = new TextField(isEdit ? String.format("%.2f", original.getPrice()) : "0.00");
        Spinner<Integer> stockSpin = new Spinner<>(0, 1_000_000, isEdit ? original.getStockQty() : 0);
        stockSpin.setEditable(true);
        Spinner<Integer> discSpin = new Spinner<>(0, 100, isEdit ? original.getDiscount() : 0);
        discSpin.setEditable(true);

        ImageView preview = new ImageView(Images.loadOrPlaceholder(currentImagePath));
        preview.setFitWidth(Images.W);
        preview.setFitHeight(Images.H);
        preview.setPreserveRatio(true);

        Button chooseImg = new Button("Выбрать фото...");
        chooseImg.getStyleClass().add("secondary-button");
        chooseImg.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Выбор изображения");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.bmp"));
            File picked = fc.showOpenDialog(stage);
            if (picked == null) return;
            try {
                String saved = Images.saveResized(picked);
                if (currentImagePath != null) Images.deleteIfExists(currentImagePath);
                currentImagePath = saved;
                preview.setImage(Images.loadOrPlaceholder(currentImagePath));
            } catch (Exception ex) {
                Dialogs.error("Ошибка изображения", ex.getMessage());
            }
        });

        VBox imgBox = new VBox(8, preview, chooseImg);
        imgBox.setAlignment(Pos.CENTER);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(15));

        int r = 0;
        form.add(new Label("ID:"), 0, r);                       form.add(idField, 1, r++);
        form.add(new Label("Наименование:"), 0, r);             form.add(nameField, 1, r++);
        form.add(new Label("Категория:"), 0, r);                form.add(categoryBox, 1, r++);
        form.add(new Label("Описание:"), 0, r);                 form.add(descField, 1, r++);
        form.add(new Label("Производитель:"), 0, r);            form.add(manufacturerBox, 1, r++);
        form.add(new Label("Поставщик:"), 0, r);                form.add(supplierBox, 1, r++);
        form.add(new Label("Цена:"), 0, r);                     form.add(priceField, 1, r++);
        form.add(new Label("Единица измерения:"), 0, r);        form.add(unitBox, 1, r++);
        form.add(new Label("Количество на складе:"), 0, r);     form.add(stockSpin, 1, r++);
        form.add(new Label("Скидка, %:"), 0, r);                form.add(discSpin, 1, r++);

        Button save = new Button(isEdit ? "Сохранить" : "Добавить");
        Button cancel = new Button("Назад");
        cancel.getStyleClass().add("secondary-button");
        Button delete = new Button("Удалить");
        delete.getStyleClass().add("danger-button");

        cancel.setOnAction(e -> stage.close());
        save.setOnAction(e -> handleSave(nameField, descField, categoryBox, manufacturerBox,
                                         supplierBox, unitBox, priceField, stockSpin, discSpin));
        delete.setOnAction(e -> handleDelete());

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        HBox actions = new HBox(10);
        actions.setPadding(new Insets(15));
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.getChildren().addAll(cancel, grow);
        if (isEdit) actions.getChildren().add(delete);
        actions.getChildren().add(save);

        HBox content = new HBox(20, imgBox, form);
        content.setPadding(new Insets(15));
        HBox.setHgrow(form, Priority.ALWAYS);

        VBox root = new VBox(10, headerBar(title), content, actions);

        Scene scene = new Scene(root, 820, 560);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle(isEdit ? "Редактирование товара" : "Добавление товара");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setOnHidden(e -> Session.setEditorOpen(false));
        stage.show();
    }

    private static HBox headerBar(Label title) {
        HBox h = new HBox(title);
        h.getStyleClass().add("header-bar");
        h.setPadding(new Insets(10, 16, 10, 16));
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        return h;
    }

    private ComboBox<Ref> combo(List<Ref> items, int selectedId) {
        ComboBox<Ref> box = new ComboBox<>();
        box.getItems().addAll(items);
        for (Ref r : items) if (r.getId() == selectedId) { box.setValue(r); break; }
        return box;
    }

    private void handleSave(TextField nameField, TextArea descField,
                             ComboBox<Ref> categoryBox, ComboBox<Ref> manufacturerBox,
                             ComboBox<Ref> supplierBox, ComboBox<Ref> unitBox,
                             TextField priceField, Spinner<Integer> stockSpin, Spinner<Integer> discSpin) {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            Dialogs.warn("Пустое поле", "Введите наименование товара.");
            return;
        }
        if (categoryBox.getValue() == null || manufacturerBox.getValue() == null
            || supplierBox.getValue() == null || unitBox.getValue() == null) {
            Dialogs.warn("Не заполнено", "Выберите категорию, производителя, поставщика и единицу измерения.");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceField.getText().replace(',', '.'));
        } catch (NumberFormatException ex) {
            Dialogs.error("Цена", "Цена должна быть числом, например 199.90.");
            return;
        }
        if (price < 0) {
            Dialogs.error("Цена", "Цена не может быть отрицательной.");
            return;
        }
        int stock = stockSpin.getValue() == null ? 0 : stockSpin.getValue();
        if (stock < 0) {
            Dialogs.error("Количество", "Количество не может быть отрицательным.");
            return;
        }
        int discount = discSpin.getValue() == null ? 0 : discSpin.getValue();

        Product p = isEdit ? original : new Product();
        p.setName(name);
        p.setDescription(descField.getText());
        p.setCategoryId(categoryBox.getValue().getId());
        p.setManufacturerId(manufacturerBox.getValue().getId());
        p.setSupplierId(supplierBox.getValue().getId());
        p.setUnitId(unitBox.getValue().getId());
        p.setPrice(Math.round(price * 100.0) / 100.0);
        p.setStockQty(stock);
        p.setDiscount(discount);
        p.setImagePath(currentImagePath);

        try {
            ProductDao dao = new ProductDao();
            if (isEdit) dao.update(p); else dao.insert(p);
            if (onSaved != null) onSaved.run();
            stage.close();
        } catch (Exception ex) {
            Dialogs.error("Ошибка сохранения", ex.getMessage());
        }
    }

    private void handleDelete() {
        if (!isEdit) return;
        try {
            ProductDao dao = new ProductDao();
            if (dao.isUsedInOrders(original.getId())) {
                Dialogs.error("Удаление невозможно",
                    "Данный товар присутствует в заказах. Его нельзя удалить.");
                return;
            }
            if (!Dialogs.confirm("Удалить товар?",
                "Товар «" + original.getName() + "» будет удалён безвозвратно.")) return;
            dao.delete(original.getId());
            Images.deleteIfExists(original.getImagePath());
            if (onSaved != null) onSaved.run();
            stage.close();
        } catch (Exception ex) {
            Dialogs.error("Ошибка удаления", ex.getMessage());
        }
    }
}
