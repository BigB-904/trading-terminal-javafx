package io.github.bigb904.tradingterminal.ui;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import io.github.bigb904.tradingterminal.model.PortfolioHolding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.DecimalFormat;
import java.util.function.Consumer;

public final class PortfolioWatchPane extends BorderPane {

    private final ObservableList<PortfolioHolding> holdings = DummyDataStore.createPortfolioHoldings();
    private final Consumer<String> messageLogger;
    private final DecimalFormat moneyFmt = new DecimalFormat("#,##0.00");

    private final TextField portfolioWorthField = createReadOnlyField();
    private final TextField ledgerBalanceField = createReadOnlyField();
    private final TextField soldCollateralsField = createReadOnlyField();
    private final TextField netWorthField = createReadOnlyField();
    private final TextField totalInvestmentField = createReadOnlyField();
    private final TextField totalPlField = createReadOnlyField();
    private final Label selectedScripInfo = new Label("ENGRO  Engro Corporation Limited. - Chemicals Sector");

    private double ledgerBalance = 27.00;
    private double soldCollaterals = 0.00;

    public PortfolioWatchPane(Consumer<String> messageLogger) {
        this.messageLogger = messageLogger;
        setPadding(new Insets(4));
        setStyle("-fx-background-color: #e6ebf2;");

        HBox topBar = new HBox(10);
        topBar.getStyleClass().add("sub-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> accountBox = new ComboBox<>();
        accountBox.getItems().addAll("CKHI000", "CKHI001");
        accountBox.setValue("CKHI000");

        selectedScripInfo.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a3352;");

        Button liquidateSelectedBtn = new Button("Liquidate Selected");
        liquidateSelectedBtn.getStyleClass().add("classic-button");

        Button liquidateAllBtn = new Button("Liquidate All Security Holdings");
        liquidateAllBtn.getStyleClass().add("classic-button");
        liquidateAllBtn.setStyle("-fx-font-weight: bold; -fx-text-fill: #881111;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(
                new Label("Account:"), accountBox,
                new Separator(), selectedScripInfo, spacer,
                liquidateSelectedBtn, liquidateAllBtn
        );
        setTop(topBar);

        TableView<PortfolioHolding> table = createHoldingsTable();
        setCenter(table);

        liquidateSelectedBtn.setOnAction(e -> {
            PortfolioHolding sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                Dialogs.warn(Dialogs.windowOf(this), "Liquidate", "Please select a security holding row first.");
                return;
            }
            if (Dialogs.confirm(Dialogs.windowOf(this), "Liquidate Security Holding",
                    "Liquidate " + sel.getNetQuantity() + " shares of " + sel.getScrip()
                            + " worth Rs. " + moneyFmt.format(sel.getCurrentWorth()) + "?")) {
                soldCollaterals += sel.getCurrentWorth();
                holdings.remove(sel);
                recalculateSummary();
                messageLogger.accept("Liquidation order submitted for " + sel.getScrip() + ".");
            }
        });

        liquidateAllBtn.setOnAction(e -> {
            if (holdings.isEmpty()) return;
            if (Dialogs.confirm(Dialogs.windowOf(this), "Liquidate All Security Holdings",
                    "Are you sure you want to liquidate ALL security holdings in account " + accountBox.getValue() + "?")) {
                double totalWorth = holdings.stream().mapToDouble(PortfolioHolding::getCurrentWorth).sum();
                soldCollaterals += totalWorth;
                holdings.clear();
                recalculateSummary();
                messageLogger.accept("Liquidate All Security Holdings executed. Sold Collaterals updated to Rs. " + moneyFmt.format(soldCollaterals));
            }
        });

        setBottom(buildSummaryPanel());
        recalculateSummary();
    }

    @SuppressWarnings("unchecked")
    private TableView<PortfolioHolding> createHoldingsTable() {
        TableView<PortfolioHolding> table = new TableView<>(holdings);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<PortfolioHolding, String> mktCol = new TableColumn<>("Mkt");
        mktCol.setCellValueFactory(c -> c.getValue().mktProperty());
        mktCol.setMaxWidth(48);

        TableColumn<PortfolioHolding, String> scripCol = new TableColumn<>("Scrip");
        scripCol.setCellValueFactory(c -> c.getValue().scripProperty());
        scripCol.setStyle("-fx-font-weight: bold;");

        TableColumn<PortfolioHolding, Number> qtyCol = new TableColumn<>("Net Quantity");
        qtyCol.setCellValueFactory(c -> c.getValue().netQuantityProperty());
        qtyCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        TableColumn<PortfolioHolding, Number> avgCol = formatMoneyCol("Avg. Price", c -> c.getValue().avgPriceProperty(), false);
        TableColumn<PortfolioHolding, Number> curCol = formatMoneyCol("Current Price", c -> c.getValue().currentPriceProperty(), false);
        TableColumn<PortfolioHolding, Number> worthCol = formatMoneyCol("Current Worth", c -> new ReadOnlyObjectWrapper<>(c.getValue().getCurrentWorth()), false);
        TableColumn<PortfolioHolding, Number> plCol = formatMoneyCol("Profit/Loss", c -> new ReadOnlyObjectWrapper<>(c.getValue().getProfitLoss()), true);

        TableColumn<PortfolioHolding, String> stateCol = new TableColumn<>("State");
        stateCol.setCellValueFactory(c -> c.getValue().stateProperty());
        stateCol.setMaxWidth(55);
        stateCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<PortfolioHolding, Void> tradeCol = new TableColumn<>("Action");
        tradeCol.setMaxWidth(75);
        tradeCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Trade");
            {
                btn.getStyleClass().add("trade-btn");
                btn.setOnAction(e -> {
                    PortfolioHolding h = getTableView().getItems().get(getIndex());
                    messageLogger.accept("Portfolio Trade triggered for " + h.getScrip() + " (Qty: " + h.getNetQuantity() + ")");
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
                setAlignment(Pos.CENTER);
            }
        });

        table.getColumns().addAll(mktCol, scripCol, qtyCol, avgCol, curCol, worthCol, plCol, stateCol, tradeCol);

        table.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                selectedScripInfo.setText(n.getScrip() + "  " + n.getDescription());
            }
        });

        return table;
    }

    private TableColumn<PortfolioHolding, Number> formatMoneyCol(
            String title,
            javafx.util.Callback<TableColumn.CellDataFeatures<PortfolioHolding, Number>, javafx.beans.value.ObservableValue<Number>> factory,
            boolean colorizeSign) {
        TableColumn<PortfolioHolding, Number> col = new TableColumn<>(title);
        col.setCellValueFactory(factory);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                    setStyle("");
                } else {
                    double v = item.doubleValue();
                    setText(moneyFmt.format(v));
                    setAlignment(Pos.CENTER_RIGHT);
                    if (colorizeSign) {
                        setStyle(v < 0 ? "-fx-text-fill: #cc0000; -fx-font-weight: bold;"
                                : "-fx-text-fill: #006600; -fx-font-weight: bold;");
                    }
                }
            }
        });
        return col;
    }

    private GridPane buildSummaryPanel() {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("summary-box");
        grid.setHgap(14);
        grid.setVgap(6);

        grid.add(new Label("Investment Rs.:"), 0, 0);
        grid.add(totalInvestmentField, 1, 0);

        grid.add(new Label("Portfolio Worth Rs.:"), 2, 0);
        grid.add(portfolioWorthField, 3, 0);

        grid.add(new Label("Profit/Loss Rs.:"), 4, 0);
        grid.add(totalPlField, 5, 0);

        grid.add(new Label("Ledger Balance Rs.:"), 0, 1);
        grid.add(ledgerBalanceField, 1, 1);

        grid.add(new Label("Sold Collaterals Rs.:"), 2, 1);
        grid.add(soldCollateralsField, 3, 1);

        Label nwLbl = new Label("Net Worth Rs.:");
        nwLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f3a6d;");
        netWorthField.setStyle("-fx-background-color: #dceeff; -fx-border-color: #3c7fb1; -fx-font-weight: bold; -fx-alignment: center-right;");
        grid.add(nwLbl, 4, 1);
        grid.add(netWorthField, 5, 1);

        return grid;
    }

    private void recalculateSummary() {
        double investment = holdings.stream().mapToDouble(PortfolioHolding::getInvestment).sum();
        double portfolioWorth = holdings.stream().mapToDouble(PortfolioHolding::getCurrentWorth).sum();
        double pl = portfolioWorth - investment;
        double netWorth = portfolioWorth + ledgerBalance + soldCollaterals;

        totalInvestmentField.setText(moneyFmt.format(investment));
        portfolioWorthField.setText(moneyFmt.format(portfolioWorth));
        totalPlField.setText(moneyFmt.format(pl));
        totalPlField.setStyle(pl < 0
                ? "-fx-text-fill: #cc0000; -fx-font-weight: bold; -fx-alignment: center-right; -fx-background-color: #f8f9fb; -fx-border-color: #8f9fb3;"
                : "-fx-text-fill: #006600; -fx-font-weight: bold; -fx-alignment: center-right; -fx-background-color: #f8f9fb; -fx-border-color: #8f9fb3;");
        ledgerBalanceField.setText(moneyFmt.format(ledgerBalance));
        soldCollateralsField.setText(moneyFmt.format(soldCollaterals));
        netWorthField.setText(moneyFmt.format(netWorth));
    }

    private static TextField createReadOnlyField() {
        TextField tf = new TextField();
        tf.setEditable(false);
        tf.setPrefWidth(115);
        tf.getStyleClass().add("summary-field");
        return tf;
    }
}
