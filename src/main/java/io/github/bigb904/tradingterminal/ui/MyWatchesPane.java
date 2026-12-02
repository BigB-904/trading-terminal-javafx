package io.github.bigb904.tradingterminal.ui;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import io.github.bigb904.tradingterminal.model.MarketQuote;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Consumer;

public final class MyWatchesPane extends BorderPane {

    private final ObservableList<MarketQuote> masterQuotes = DummyDataStore.createProfile1Quotes();
    private final Consumer<String> messageLogger;
    private final Consumer<MarketQuote> onScripSelected;
    private final TabPane innerProfileTabs = new TabPane();

    public MyWatchesPane(Consumer<String> messageLogger, Consumer<MarketQuote> onScripSelected, PortfolioWatchPane portfolioWatchPane) {
        this.messageLogger = messageLogger;
        this.onScripSelected = onScripSelected;

        TabPane outerTabs = new TabPane();
        outerTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab myWatchesTab = new Tab("My Watches");
        myWatchesTab.setContent(buildInnerProfileTabs(portfolioWatchPane));

        Tab tradeLogTab = new Tab("Trade Log");
        tradeLogTab.setContent(buildLogPlaceholder("Trade Log", "No executed trades recorded in the current session."));

        Tab outstandingTab = new Tab("Outstanding Log");
        outstandingTab.setContent(buildLogPlaceholder("Outstanding Log", "No pending outstanding limit orders."));

        Tab activityTab = new Tab("Activity Log");
        activityTab.setContent(buildLogPlaceholder("Activity Log", "Session initialized for Account CKHI000 (REG Market)."));

        outerTabs.getTabs().addAll(myWatchesTab, tradeLogTab, outstandingTab, activityTab);
        setCenter(outerTabs);
    }

    public void selectPortfolioWatchTab() {
        for (Tab t : innerProfileTabs.getTabs()) {
            if ("Portfolio Watch".equals(t.getText())) {
                innerProfileTabs.getSelectionModel().select(t);
                break;
            }
        }
    }

    public void selectFirstProfileTab() {
        innerProfileTabs.getSelectionModel().select(0);
    }

    private TabPane buildInnerProfileTabs(PortfolioWatchPane portfolioWatchPane) {
        innerProfileTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab p1 = new Tab("1st Profile", buildMarketMonitorContent("1st Profile"));
        Tab p2 = new Tab("2nd Profile", buildMarketMonitorContent("2nd Profile"));
        Tab p3 = new Tab("3rd Profile", buildMarketMonitorContent("3rd Profile"));
        Tab sector = new Tab("Sector Watch", buildMarketMonitorContent("Sector Watch"));
        Tab index = new Tab("Index Watch", buildMarketMonitorContent("Index Watch"));
        Tab spot = new Tab("Spot Watch", buildMarketMonitorContent("Spot Watch"));
        Tab future = new Tab("Future Watch", buildMarketMonitorContent("Future Watch"));
        Tab cap = new Tab("Cap Watch", buildMarketMonitorContent("Cap Watch"));
        Tab portfolio = new Tab("Portfolio Watch", portfolioWatchPane);

        innerProfileTabs.getTabs().addAll(p1, p2, p3, sector, index, spot, future, cap, portfolio);
        return innerProfileTabs;
    }

    private BorderPane buildMarketMonitorContent(String profileName) {
        BorderPane pane = new BorderPane();

        HBox searchBar = new HBox(8);
        searchBar.getStyleClass().add("sub-bar");
        searchBar.setAlignment(Pos.CENTER_LEFT);

        Label browseLbl = new Label("Scrip Browse");
        browseLbl.setStyle("-fx-font-weight: bold;");
        Label scripLbl = new Label("Scrip");
        scripLbl.setStyle("-fx-font-weight: bold;");

        TextField searchField = new TextField();
        searchField.setPromptText("Search scrip...");
        searchField.setPrefWidth(85);

        Label selectedSectorLbl = new Label("Engro Foods Limited. - Sector");
        selectedSectorLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #1b2c44;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button saveProfileBtn = new Button("Save Profile");
        saveProfileBtn.getStyleClass().add("classic-button");
        saveProfileBtn.setOnAction(e -> {
            messageLogger.accept("Profile '" + profileName + "' saved successfully.");
            Dialogs.info(Dialogs.windowOf(pane), "Save Profile", profileName + " watchlist layout saved for this session.");
        });

        searchBar.getChildren().addAll(browseLbl, scripLbl, searchField, selectedSectorLbl, spacer, saveProfileBtn);
        pane.setTop(searchBar);

        FilteredList<MarketQuote> filtered = new FilteredList<>(masterQuotes, p -> true);
        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String query = newV == null ? "" : newV.trim().toLowerCase();
            filtered.setPredicate(q -> query.isEmpty()
                    || q.getScrip().toLowerCase().contains(query)
                    || q.getCompanyName().toLowerCase().contains(query));
        });

        TableView<MarketQuote> table = createMarketTable(filtered, selectedSectorLbl);
        pane.setCenter(table);
        return pane;
    }

    @SuppressWarnings("unchecked")
    private TableView<MarketQuote> createMarketTable(FilteredList<MarketQuote> data, Label selectedSectorLbl) {
        TableView<MarketQuote> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        DecimalFormat df2 = new DecimalFormat("0.00");
        NumberFormat intFmt = NumberFormat.getIntegerInstance(Locale.US);

        TableColumn<MarketQuote, String> mktCol = new TableColumn<>("Mkt");
        mktCol.setCellValueFactory(c -> c.getValue().mktProperty());
        mktCol.setPrefWidth(38);

        TableColumn<MarketQuote, String> scripCol = new TableColumn<>("Scrip");
        scripCol.setCellValueFactory(c -> c.getValue().scripProperty());
        scripCol.setPrefWidth(68);
        scripCol.setStyle("-fx-font-weight: bold;");

        TableColumn<MarketQuote, Number> lastCol = createDoubleCol("LastPrice", c -> c.getValue().lastPriceProperty(), df2, 66, null);
        TableColumn<MarketQuote, Number> chgCol = createDoubleCol("Change", c -> c.getValue().changeProperty(), df2, 58, "CHANGE");

        TableColumn<MarketQuote, String> buyCol = createStyledStringCol("Buy", c -> c.getValue().buyProperty(), "#0022aa", MarketQuote::getBuyHighlight, 58);
        TableColumn<MarketQuote, String> bVolCol = createStyledStringCol("BVol", c -> c.getValue().bVolProperty(), "#0022aa", MarketQuote::getBVolHighlight, 58);
        TableColumn<MarketQuote, String> sellCol = createStyledStringCol("Sell", c -> c.getValue().sellProperty(), "#b0156a", MarketQuote::getSellHighlight, 58);
        TableColumn<MarketQuote, String> sVolCol = createStyledStringCol("SVol", c -> c.getValue().sVolProperty(), "#b0156a", MarketQuote::getSVolHighlight, 64);

        TableColumn<MarketQuote, Number> highCol = createDoubleCol("High", c -> c.getValue().highProperty(), df2, 58, null);
        TableColumn<MarketQuote, Number> lowCol = createDoubleCol("Low", c -> c.getValue().lowProperty(), df2, 58, null);

        TableColumn<MarketQuote, Number> totVolCol = new TableColumn<>("TotalVolume");
        totVolCol.setCellValueFactory(c -> c.getValue().totalVolumeProperty());
        totVolCol.setPrefWidth(78);
        totVolCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : intFmt.format(item.longValue()));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });

        TableColumn<MarketQuote, Number> avgCol = createDoubleCol("Average", c -> c.getValue().averageProperty(), df2, 60, null);
        TableColumn<MarketQuote, Number> closeCol = createDoubleCol("ClosePrice", c -> c.getValue().closePriceProperty(), df2, 66, null);

        TableColumn<MarketQuote, Void> tradeCol = new TableColumn<>("Trade");
        tradeCol.setPrefWidth(64);
        tradeCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Trade");
            {
                btn.getStyleClass().add("trade-btn");
                btn.setOnAction(e -> {
                    MarketQuote quote = getTableView().getItems().get(getIndex());
                    messageLogger.accept("Order Ticket opened for " + quote.getScrip() + " @ LastPrice Rs. " + df2.format(quote.getLastPrice()));
                    Dialogs.info(Dialogs.windowOf(this), "Quick Order Ticket",
                            "Scrip: " + quote.getScrip() + " (" + quote.getMkt() + ")\nLast Price: Rs. "
                                    + df2.format(quote.getLastPrice()) + "\nBid: " + quote.getBuy() + " | Ask: " + quote.getSell()
                                    + "\n\nOrder entry is not part of this demo.");
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
                setAlignment(Pos.CENTER);
            }
        });

        TableColumn<MarketQuote, Number> totTrdCol = new TableColumn<>("TotTrd");
        totTrdCol.setCellValueFactory(c -> c.getValue().totTrdProperty());
        totTrdCol.setPrefWidth(48);
        totTrdCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        table.getColumns().addAll(
                mktCol, scripCol, lastCol, chgCol, buyCol, bVolCol, sellCol, sVolCol,
                highCol, lowCol, totVolCol, avgCol, closeCol, tradeCol, totTrdCol
        );

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedSectorLbl.setText(newSel.getCompanyName());
                onScripSelected.accept(newSel);
            }
        });

        return table;
    }

    private TableColumn<MarketQuote, Number> createDoubleCol(
            String title,
            javafx.util.Callback<TableColumn.CellDataFeatures<MarketQuote, Number>, javafx.beans.value.ObservableValue<Number>> factory,
            DecimalFormat fmt, double width, String mode) {
        TableColumn<MarketQuote, Number> col = new TableColumn<>(title);
        col.setCellValueFactory(factory);
        col.setPrefWidth(width);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                    setStyle("");
                } else {
                    double val = item.doubleValue();
                    setText(fmt.format(val));
                    setAlignment(Pos.CENTER_RIGHT);
                    if ("CHANGE".equals(mode)) {
                        setStyle(val < 0 ? "-fx-text-fill: #cc0000; -fx-font-weight: bold;"
                                : "-fx-text-fill: #006600; -fx-font-weight: bold;");
                    }
                }
            }
        });
        return col;
    }

    private TableColumn<MarketQuote, String> createStyledStringCol(
            String title,
            javafx.util.Callback<TableColumn.CellDataFeatures<MarketQuote, String>, javafx.beans.value.ObservableValue<String>> factory,
            String textColor,
            java.util.function.Function<MarketQuote, String> bgFn,
            double width) {
        TableColumn<MarketQuote, String> col = new TableColumn<>(title);
        col.setCellValueFactory(factory);
        col.setPrefWidth(width);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                    setStyle("");
                } else {
                    setText(item);
                    setAlignment(Pos.CENTER_RIGHT);
                    MarketQuote row = getTableRow() != null ? getTableRow().getItem() : null;
                    String bg = row != null ? bgFn.apply(row) : "";
                    String style = "-fx-text-fill: " + textColor + ";";
                    if (bg != null && !bg.isEmpty()) {
                        style += " -fx-background-color: " + bg + ";";
                    }
                    setStyle(style);
                }
            }
        });
        return col;
    }

    private VBox buildLogPlaceholder(String title, String message) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #f4f5f7;");
        Label h = new Label(title);
        h.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        box.getChildren().addAll(h, new Label(message));
        return box;
    }
}
