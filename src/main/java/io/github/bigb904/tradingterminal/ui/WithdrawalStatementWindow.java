package io.github.bigb904.tradingterminal.ui;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import io.github.bigb904.tradingterminal.model.WithdrawalRecord;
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

public class WithdrawalStatementWindow {

    public static void show(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.setTitle("Cash Withdrawal Statement");

        FilteredList<WithdrawalRecord> filtered = new FilteredList<>(DummyDataStore.WITHDRAWAL_RECORDS,
                r -> r.getAccountNo().equals(LoginStage.DEMO_USER));

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #ece9d8;");

        VBox topFilters = new VBox(8);
        topFilters.setPadding(new Insets(10, 12, 8, 12));

        ComboBox<String> accBox = new ComboBox<>();
        accBox.getItems().addAll("CKHI000", "CKHI001");
        accBox.setValue("CKHI000");

        ComboBox<String> nameBox = new ComboBox<>();
        nameBox.getItems().addAll("ABC", "XYZ");
        nameBox.setValue("ABC");
        nameBox.setPrefWidth(210);

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Demo: " + DummyDataStore.DEMO_PIN);
        pinField.setPrefWidth(85);

        Hyperlink forgotPin = new Hyperlink("Forgot PIN?");
        forgotPin.getStyleClass().add("hyperlink-red");
        forgotPin.setOnAction(e -> Dialogs.info(stage, "Forgot PIN", "This demo doesn't send email. The demo PIN is " + DummyDataStore.DEMO_PIN + "."));

        HBox row1 = new HBox(10, new Label("Account"), accBox, new Label("Name"), nameBox, new Label("PIN"), pinField, forgotPin);
        row1.setAlignment(Pos.CENTER_LEFT);

        DatePicker startDate = new DatePicker(LocalDate.of(2011, 1, 1));
        startDate.setPrefWidth(125);
        DatePicker endDate = new DatePicker(LocalDate.now());
        endDate.setPrefWidth(125);

        Button getBtn = new Button("Get");
        getBtn.getStyleClass().add("classic-button");
        getBtn.setPrefWidth(65);
        getBtn.setStyle("-fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button pdfBtn = new Button("Save PDF");
        pdfBtn.getStyleClass().add("classic-button");
        Button printBtn = new Button("Print");
        printBtn.getStyleClass().add("classic-button");

        HBox row2 = new HBox(10, new Label("Start Date"), startDate, new Label("End Date"), endDate, getBtn, spacer, pdfBtn, printBtn);
        row2.setAlignment(Pos.CENTER_LEFT);

        topFilters.getChildren().addAll(row1, row2);
        root.setTop(topFilters);

        TableView<WithdrawalRecord> table = createTable(filtered);
        table.getStyleClass().add("history-table");
        VBox wrap = new VBox(table);
        wrap.setPadding(new Insets(4, 10, 10, 10));
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setCenter(wrap);

        Label statusLbl = new Label(filtered.size() + " Withdrawal record(s) found.");
        HBox statusBar = new HBox(statusLbl);
        statusBar.getStyleClass().add("status-bar");
        root.setBottom(statusBar);

        getBtn.setOnAction(e -> {
            // The original showed the statement for any PIN
            if (!DummyDataStore.DEMO_PIN.equals(pinField.getText())) {
                Dialogs.warn(stage, "PIN", "Please enter the correct PIN to view the statement.");
                return;
            }
            LocalDate s = startDate.getValue();
            LocalDate en = endDate.getValue();
            String acc = accBox.getValue();
            filtered.setPredicate(rec -> {
                if (!rec.getAccountNo().equals(acc)) return false;
                if (s != null && rec.getRequestedDate().isBefore(s)) return false;
                if (en != null && rec.getRequestedDate().isAfter(en)) return false;
                return true;
            });
            statusLbl.setText(filtered.size() + " Withdrawal record(s) found.");
        });

        pdfBtn.setOnAction(e -> Printing.print(stage, table, "Cash Withdrawal Statement"));
        printBtn.setOnAction(e -> Printing.print(stage, table, "Cash Withdrawal Statement"));

        Scene scene = new Scene(root, 760, 400);
        scene.getStylesheets().add(Objects.requireNonNull(WithdrawalStatementWindow.class.getResource("/io/github/bigb904/tradingterminal/terminal.css")).toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    @SuppressWarnings("unchecked")
    private static TableView<WithdrawalRecord> createTable(FilteredList<WithdrawalRecord> data) {
        TableView<WithdrawalRecord> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMM dd, yyyy");

        TableColumn<WithdrawalRecord, LocalDate> dateCol = new TableColumn<>("Requested Date");
        dateCol.setCellValueFactory(c -> c.getValue().requestedDateProperty());
        dateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(dtf));
            }
        });

        TableColumn<WithdrawalRecord, Number> reqCol = moneyCol("Amount Requested", c -> c.getValue().amountRequestedProperty(), df);
        TableColumn<WithdrawalRecord, Number> appCol = moneyCol("Amount Approved", c -> c.getValue().amountApprovedProperty(), df);

        TableColumn<WithdrawalRecord, String> modeCol = new TableColumn<>("Withdrawal Mode");
        modeCol.setCellValueFactory(c -> c.getValue().withdrawalModeProperty());

        TableColumn<WithdrawalRecord, String> commentsCol = new TableColumn<>("Comments");
        commentsCol.setCellValueFactory(c -> c.getValue().commentsProperty());

        TableColumn<WithdrawalRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> c.getValue().statusProperty());
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                    setStyle("");
                } else {
                    setText(item);
                    if ("Approved".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #006600; -fx-font-weight: bold;");
                    else if ("Declined".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #cc0000; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #b36b00; -fx-font-weight: bold;");
                }
            }
        });

        table.getColumns().addAll(dateCol, reqCol, appCol, modeCol, commentsCol, statusCol);
        return table;
    }

    private static TableColumn<WithdrawalRecord, Number> moneyCol(
            String title,
            javafx.util.Callback<TableColumn.CellDataFeatures<WithdrawalRecord, Number>, javafx.beans.value.ObservableValue<Number>> factory,
            DecimalFormat df) {
        TableColumn<WithdrawalRecord, Number> col = new TableColumn<>(title);
        col.setCellValueFactory(factory);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : df.format(item.doubleValue()));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });
        return col;
    }
}
