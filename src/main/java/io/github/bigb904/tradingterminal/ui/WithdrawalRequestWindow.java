package io.github.bigb904.tradingterminal.ui;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import io.github.bigb904.tradingterminal.model.WithdrawalRecord;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.Objects;
import java.util.function.Consumer;

public class WithdrawalRequestWindow {

    public static void show(Stage owner, Consumer<String> messageLogger) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.setTitle("Cash Withdrawal Request");
        stage.setResizable(false);

        DecimalFormat df = new DecimalFormat("0.00");

        VBox root = new VBox(10);
        root.setStyle("-fx-background-color: #ece9d8;");

        HBox banner = new HBox();
        banner.setPadding(new Insets(12, 16, 12, 16));
        banner.setStyle("-fx-background-color: linear-gradient(to right, #ffffff 0%, #e7ecf3 100%); -fx-border-color: transparent transparent #b8b8ae transparent;");
        Label bannerTitle = new Label("Cash Withdrawal Request");
        bannerTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1b2c44;");
        banner.getChildren().add(bannerTitle);

        VBox content = new VBox(10);
        content.setPadding(new Insets(6, 18, 14, 18));

        Label instruction = new Label("Please select the account for which you wish to make Cash Withdrawal");

        ComboBox<String> accountBox = new ComboBox<>();
        accountBox.getItems().addAll("CKHI000", "CKHI001");
        accountBox.setValue("CKHI000");
        accountBox.setPrefWidth(175);

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Demo: " + DummyDataStore.DEMO_PIN);
        pinField.setPrefWidth(115);

        HBox accPinRow = new HBox(10, new Label("Account No"), accountBox, new Label("PIN"), pinField);
        accPinRow.setAlignment(Pos.CENTER_LEFT);

        Hyperlink stmtLink = new Hyperlink("Cash Withdrawal Statement");
        stmtLink.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a2a3a;");
        stmtLink.setOnAction(e -> WithdrawalStatementWindow.show(owner));

        Region linkSpacer = new Region();
        HBox.setHgrow(linkSpacer, Priority.ALWAYS);

        Hyperlink forgotPinLink = new Hyperlink("Forgot PIN?");
        forgotPinLink.getStyleClass().add("hyperlink-red");
        forgotPinLink.setOnAction(e -> Dialogs.info(stage, "Forgot PIN", "This demo doesn't send email. The demo PIN is " + DummyDataStore.DEMO_PIN + "."));

        HBox linksRow = new HBox(stmtLink, linkSpacer, forgotPinLink);
        linksRow.setAlignment(Pos.CENTER_LEFT);

        TextField availableField = new TextField(df.format(DummyDataStore.availableBalance(accountBox.getValue())));
        availableField.setEditable(false);
        availableField.setPrefWidth(110);
        availableField.setAlignment(Pos.CENTER_RIGHT);
        availableField.setStyle("-fx-background-color: #f4f4f0;");

        TextField withdrawalField = new TextField();
        withdrawalField.setPromptText("0.00");
        withdrawalField.setPrefWidth(110);
        withdrawalField.setAlignment(Pos.CENTER_RIGHT);

        TextField remainingField = new TextField(df.format(DummyDataStore.availableBalance(accountBox.getValue())));
        remainingField.setEditable(false);
        remainingField.setPrefWidth(110);
        remainingField.setAlignment(Pos.CENTER_RIGHT);
        remainingField.setStyle("-fx-background-color: #f4f4f0; -fx-font-weight: bold;");

        Runnable updateRemaining = () -> {
            double avail = DummyDataStore.availableBalance(accountBox.getValue());
            availableField.setText(df.format(avail));
            String raw = withdrawalField.getText().trim();
            if (raw.isEmpty()) {
                remainingField.setText(df.format(avail));
                remainingField.setStyle("-fx-background-color: #f4f4f0; -fx-font-weight: bold; -fx-text-fill: #111111;");
                return;
            }
            try {
                double req = Double.parseDouble(raw);
                double rem = avail - req;
                remainingField.setText(df.format(rem));
                if (rem < 0 || req < 0) {
                    remainingField.setStyle("-fx-background-color: #ffe5e5; -fx-font-weight: bold; -fx-text-fill: #cc0000;");
                } else {
                    remainingField.setStyle("-fx-background-color: #f4f4f0; -fx-font-weight: bold; -fx-text-fill: #006600;");
                }
            } catch (NumberFormatException ex) {
                remainingField.setText("Invalid");
                remainingField.setStyle("-fx-background-color: #ffe5e5; -fx-font-weight: bold; -fx-text-fill: #cc0000;");
            }
        };

        withdrawalField.textProperty().addListener((obs, o, n) -> updateRemaining.run());
        accountBox.valueProperty().addListener((obs, o, n) -> updateRemaining.run());

        GridPane calcGrid = new GridPane();
        calcGrid.setHgap(8);
        calcGrid.setVgap(4);
        calcGrid.add(new Label("Available Amount"), 1, 0);
        calcGrid.add(new Label("Withdrawal Amount"), 3, 0);
        calcGrid.add(new Label("Remaining Amount"), 5, 0);
        calcGrid.add(new Label("Rs."), 0, 1);
        calcGrid.add(availableField, 1, 1);
        calcGrid.add(new Label("-"), 2, 1);
        calcGrid.add(withdrawalField, 3, 1);
        calcGrid.add(new Label("="), 4, 1);
        calcGrid.add(remainingField, 5, 1);

        ToggleGroup modeGroup = new ToggleGroup();

        RadioButton chequeDeliveryRb = new RadioButton("Cheque Delivery");
        chequeDeliveryRb.setToggleGroup(modeGroup);
        chequeDeliveryRb.setSelected(true);
        chequeDeliveryRb.setStyle("-fx-font-weight: bold;");
        Label deliveryDesc = new Label("Please select this option if you would like us to send cheque at your registered Address.");
        deliveryDesc.setWrapText(true);
        deliveryDesc.setPadding(new Insets(0, 0, 0, 22));

        RadioButton chequePickupRb = new RadioButton("Cheque Pickup");
        chequePickupRb.setToggleGroup(modeGroup);
        chequePickupRb.setStyle("-fx-font-weight: bold;");
        ComboBox<String> branchBox = new ComboBox<>();
        branchBox.getItems().addAll("Please select", "Karachi Head Office", "Islamabad F-7 Branch", "Lahore Gulberg Branch");
        branchBox.setValue("Please select");
        branchBox.setDisable(true);
        HBox pickupHeader = new HBox(18, chequePickupRb, branchBox);
        pickupHeader.setAlignment(Pos.CENTER_LEFT);
        Label pickupDesc = new Label("Please select this option if you would like to pickup cheque from our branches.");
        pickupDesc.setWrapText(true);
        pickupDesc.setPadding(new Insets(0, 0, 0, 22));

        RadioButton onlineTransferRb = new RadioButton("Online Fund Transfer");
        onlineTransferRb.setToggleGroup(modeGroup);
        onlineTransferRb.setStyle("-fx-font-weight: bold;");
        TextField bankAccField = new TextField();
        bankAccField.setPromptText("Bank Account No");
        bankAccField.setPrefWidth(125);
        bankAccField.setDisable(true);
        HBox onlineHeader = new HBox(10, onlineTransferRb, new Label("Account No"), bankAccField);
        onlineHeader.setAlignment(Pos.CENTER_LEFT);
        Label onlineDesc = new Label("Please select this option if you would like us to transfer your withdrawal amount to your registered bank account.");
        onlineDesc.setWrapText(true);
        onlineDesc.setPadding(new Insets(0, 0, 0, 22));

        modeGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            branchBox.setDisable(newT != chequePickupRb);
            bankAccField.setDisable(newT != onlineTransferRb);
        });

        VBox modesBox = new VBox(6,
                chequeDeliveryRb, deliveryDesc, new Separator(),
                pickupHeader, pickupDesc, new Separator(),
                onlineHeader, onlineDesc
        );
        modesBox.setPadding(new Insets(6, 0, 6, 0));

        TextArea commentsArea = new TextArea();
        commentsArea.setPromptText("Please enter your comments (if required)");
        commentsArea.setPrefRowCount(3);
        commentsArea.setWrapText(true);

        Button submitBtn = new Button("Submit");
        submitBtn.getStyleClass().add("classic-button");
        submitBtn.setPrefWidth(82);
        submitBtn.setOnAction(e -> {
            // The original accepted any non-empty PIN (and pre-filled one)
            if (!DummyDataStore.DEMO_PIN.equals(pinField.getText())) {
                Dialogs.warn(stage, "PIN", "Please enter the correct PIN.");
                return;
            }
            double avail = DummyDataStore.availableBalance(accountBox.getValue());
            double amount;
            try {
                amount = Double.parseDouble(withdrawalField.getText().trim());
            } catch (NumberFormatException ex) {
                Dialogs.warn(stage, "Amount", "Please enter a valid numeric Withdrawal Amount.");
                return;
            }
            if (amount <= 0 || amount > avail) {
                Dialogs.warn(stage, "Amount", "Withdrawal Amount must be greater than 0 and not exceed Available Amount (Rs. " + df.format(avail) + ").");
                return;
            }

            String mode;
            if (chequeDeliveryRb.isSelected()) mode = "Cheque Delivery";
            else if (chequePickupRb.isSelected()) {
                if ("Please select".equals(branchBox.getValue())) {
                    Dialogs.warn(stage, "Cheque Pickup", "Please select a branch for Cheque Pickup.");
                    return;
                }
                mode = "Cheque Pickup (" + branchBox.getValue() + ")";
            } else {
                if (bankAccField.getText().trim().isEmpty()) {
                    Dialogs.warn(stage, "Bank Transfer", "Please enter your bank account number.");
                    return;
                }
                mode = "Bank Transfer";
            }

            DummyDataStore.WITHDRAWAL_RECORDS.add(0, new WithdrawalRecord(
                    accountBox.getValue(), LocalDate.now(), amount, 0.0, mode, commentsArea.getText().trim(), "In-Process"
            ));
            messageLogger.accept("Cash Withdrawal Request submitted: Rs. " + df.format(amount) + " via " + mode + " (In-Process).");
            Dialogs.info(stage, "Cash Withdrawal Request",
                    "Request submitted.\nAmount: Rs. " + df.format(amount) + "\nMode: " + mode + "\nStatus: In-Process");
            stage.close();
        });

        HBox submitRow = new HBox(submitBtn);
        submitRow.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(
                instruction, accPinRow, linksRow, new Separator(),
                calcGrid, new Separator(), modesBox, commentsArea, submitRow
        );

        root.getChildren().addAll(banner, content);

        Scene scene = new Scene(root, 465, 560);
        scene.getStylesheets().add(Objects.requireNonNull(WithdrawalRequestWindow.class.getResource("/io/github/bigb904/tradingterminal/terminal.css")).toExternalForm());
        stage.setScene(scene);
        stage.show();
    }
}
