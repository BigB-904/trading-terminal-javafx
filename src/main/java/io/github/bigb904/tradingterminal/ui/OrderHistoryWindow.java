package io.github.bigb904.tradingterminal.ui;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import io.github.bigb904.tradingterminal.model.OrderHistoryRecord;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class OrderHistoryWindow {

    public static void show(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.setTitle("Order History");

        ObservableList<OrderHistoryRecord> allRecords = DummyDataStore.createOrderHistory();
        FilteredList<OrderHistoryRecord> filtered = new FilteredList<>(allRecords, r -> true);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #ece9d8;");

        VBox filterPanel = new VBox(8);
        filterPanel.setPadding(new Insets(10, 12, 8, 12));
        filterPanel.setStyle("-fx-background-color: #ece9d8; -fx-border-color: transparent transparent #b0ada0 transparent;");

        ComboBox<String> accBox = new ComboBox<>();
        accBox.getItems().addAll("CKHI000", "CKHI001");
        accBox.setValue("CKHI000");
        accBox.setPrefWidth(140);

        ComboBox<String> nameBox = new ComboBox<>();
        nameBox.getItems().addAll("ABC", "XYZ");
        nameBox.setValue("ABC");
        nameBox.setPrefWidth(220);

        Region row1Spacer = new Region();
        HBox.setHgrow(row1Spacer, Priority.ALWAYS);

        Button exportPdfBtn = new Button("PDF");
        exportPdfBtn.getStyleClass().add("classic-button");
        Button printBtn = new Button("Print");
        printBtn.getStyleClass().add("classic-button");

        HBox row1 = new HBox(10, new Label("Account No"), accBox, new Label("Name"), nameBox, row1Spacer, exportPdfBtn, printBtn);
        row1.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("ALL", "BUY", "SELL");
        typeBox.setValue("ALL");
        typeBox.setPrefWidth(75);

        ComboBox<String> scripBox = new ComboBox<>();
        scripBox.getItems().addAll("ALL", "OGDC", "ANL", "ENGRO");
        scripBox.setValue("ALL");
        scripBox.setPrefWidth(95);

        DatePicker startDatePicker = new DatePicker(LocalDate.of(2011, 6, 1));
        startDatePicker.setPrefWidth(120);
        DatePicker endDatePicker = new DatePicker(LocalDate.of(2011, 9, 14));
        endDatePicker.setPrefWidth(120);

        Button getBtn = new Button("Get");
        getBtn.getStyleClass().add("classic-button");
        getBtn.setPrefWidth(64);
        getBtn.setStyle("-fx-font-weight: bold;");

        HBox row2 = new HBox(8,
                new Label("Type"), typeBox,
                new Label("Scrip"), scripBox,
                new Label("Start Date"), startDatePicker,
                new Label("End Date"), endDatePicker,
                getBtn);
        row2.setAlignment(Pos.CENTER_LEFT);

        filterPanel.getChildren().addAll(row1, row2);
        root.setTop(filterPanel);

        TableView<OrderHistoryRecord> table = createTable(filtered);
        table.getStyleClass().add("history-table");
        VBox tableWrap = new VBox(table);
        tableWrap.setPadding(new Insets(6, 10, 6, 10));
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setCenter(tableWrap);

        DateTimeFormatter longDate = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        Label recordCountLbl = new Label(filtered.size() + " Records found.");
        Region statusSpacer = new Region();
        HBox.setHgrow(statusSpacer, Priority.ALWAYS);
        Label todayLbl = new Label("Today is " + LocalDate.now().format(longDate));

        HBox statusBar = new HBox(10, recordCountLbl, statusSpacer, todayLbl);
        statusBar.getStyleClass().add("status-bar");
        root.setBottom(statusBar);

        getBtn.setOnAction(e -> {
            String acc = accBox.getValue();
            String type = typeBox.getValue();
            String scrip = scripBox.getValue();
            LocalDate start = startDatePicker.getValue();
            LocalDate end = endDatePicker.getValue();

            filtered.setPredicate(rec -> {
                if (!"ALL".equals(acc) && !rec.getAccountNo().equals(acc)) return false;
                if (!"ALL".equals(type) && !rec.getType().equals(type)) return false;
                if (!"ALL".equals(scrip) && !rec.getScrip().equals(scrip)) return false;
                if (start != null && rec.getClearingDate().isBefore(start)) return false;
                if (end != null && rec.getClearingDate().isAfter(end)) return false;
                return true;
            });
            recordCountLbl.setText(filtered.size() + " Records found.");
        });

        // Both open the print dialog; pick a PDF printer to save a PDF
        exportPdfBtn.setOnAction(e -> Printing.print(stage, table, "Order History"));
        printBtn.setOnAction(e -> Printing.print(stage, table, "Order History"));

        Scene scene = new Scene(root, 730, 440);
        scene.getStylesheets().add(Objects.requireNonNull(OrderHistoryWindow.class.getResource("/io/github/bigb904/tradingterminal/terminal.css")).toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    @SuppressWarnings("unchecked")
    private static TableView<OrderHistoryRecord> createTable(FilteredList<OrderHistoryRecord> data) {
        TableView<OrderHistoryRecord> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMM dd, yyyy");

        TableColumn<OrderHistoryRecord, String> scripCol = new TableColumn<>("Scrip");
        scripCol.setCellValueFactory(c -> c.getValue().scripProperty());

        TableColumn<OrderHistoryRecord, Number> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(c -> c.getValue().quantityProperty());
        qtyCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        TableColumn<OrderHistoryRecord, Number> rateCol = new TableColumn<>("Gross Rate");
        rateCol.setCellValueFactory(c -> c.getValue().grossRateProperty());
        rateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : df.format(item.doubleValue()));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });

        TableColumn<OrderHistoryRecord, Number> netCol = new TableColumn<>("Net Amount");
        netCol.setCellValueFactory(c -> c.getValue().netAmountProperty());
        netCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : df.format(item.doubleValue()));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });

        TableColumn<OrderHistoryRecord, LocalDate> dateCol = new TableColumn<>("Clearing Date");
        dateCol.setCellValueFactory(c -> c.getValue().clearingDateProperty());
        dateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(dtf));
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        table.getColumns().addAll(scripCol, qtyCol, rateCol, netCol, dateCol);
        return table;
    }
}
