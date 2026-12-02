package io.github.bigb904.tradingterminal.ui;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import io.github.bigb904.tradingterminal.model.MarketDepthRow;
import io.github.bigb904.tradingterminal.model.MarketQuote;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public final class MarketDepthPane extends BorderPane {

    private final Label scripValueLbl = new Label("ANL");
    private final Label lTradeValueLbl = new Label("4.49");
    private final Label footerCompanyLbl = new Label("Azgard Nine Limited - Personal G...");
    private final boolean byPrice;
    private TableView<MarketDepthRow> table;

    public MarketDepthPane(String paneTitle, ObservableList<MarketDepthRow> rows, boolean byPrice) {
        this.byPrice = byPrice;
        setStyle("-fx-border-color: #8fa3bc; -fx-border-width: 1; -fx-background-color: #dfe4ec;");

        HBox header = new HBox(6);
        header.getStyleClass().add("pane-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(paneTitle);
        title.getStyleClass().add("pane-header-title");
        header.getChildren().add(title);

        HBox metaBar = new HBox(6);
        metaBar.setPadding(new Insets(3, 6, 3, 6));
        metaBar.setStyle("-fx-background-color: #eef2f7; -fx-border-color: transparent transparent #b0bfd1 transparent;");
        metaBar.setAlignment(Pos.CENTER_LEFT);

        scripValueLbl.setStyle("-fx-background-color: white; -fx-border-color: #999999; -fx-padding: 1 5 1 5; -fx-font-weight: bold;");
        lTradeValueLbl.setStyle("-fx-background-color: white; -fx-border-color: #999999; -fx-padding: 1 5 1 5;");
        Button detailsBtn = new Button("Details");
        detailsBtn.getStyleClass().add("trade-btn");

        metaBar.getChildren().addAll(
                new Label("Market"), styledTag("REG"),
                new Label("Scrip"), scripValueLbl,
                new Label("L.Trade"), lTradeValueLbl, detailsBtn
        );

        VBox topBox = new VBox(header, metaBar);
        setTop(topBox);

        table = createDepthTable(rows);
        setCenter(table);

        HBox footer = new HBox(footerCompanyLbl);
        footer.setPadding(new Insets(2, 6, 2, 6));
        footer.setStyle("-fx-background-color: #ece9d8; -fx-border-color: #b8b8ae transparent transparent transparent;");
        footerCompanyLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #333333;");
        setBottom(footer);
    }

    /** Shows the selected scrip's header and its depth (the original only changed the header). */
    public void showQuote(MarketQuote quote, String lastPrice) {
        scripValueLbl.setText(quote.getScrip());
        lTradeValueLbl.setText(lastPrice);
        footerCompanyLbl.setText(quote.getCompanyName());
        if ("ANL".equals(quote.getScrip())) {
            table.setItems(byPrice ? DummyDataStore.createDepthByPrice() : DummyDataStore.createDepthByOrder());
        } else {
            table.setItems(DummyDataStore.depthFor(quote, byPrice));
        }
    }

    private Label styledTag(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-background-color: white; -fx-border-color: #999999; -fx-padding: 1 4 1 4;");
        return l;
    }

    @SuppressWarnings("unchecked")
    private TableView<MarketDepthRow> createDepthTable(ObservableList<MarketDepthRow> rows) {
        TableView<MarketDepthRow> table = new TableView<>(rows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<MarketDepthRow, String> bFlag = col("Flag", c -> c.getValue().buyFlagProperty(), "#0022aa", Pos.CENTER);
        TableColumn<MarketDepthRow, String> bVol = col("Volume", c -> c.getValue().buyVolumeProperty(), "#0022aa", Pos.CENTER_RIGHT);
        TableColumn<MarketDepthRow, String> bPrice = col("Price", c -> c.getValue().buyPriceProperty(), "#0022aa", Pos.CENTER_RIGHT);

        TableColumn<MarketDepthRow, String> sPrice = col("Price", c -> c.getValue().sellPriceProperty(), "#b0156a", Pos.CENTER_RIGHT);
        TableColumn<MarketDepthRow, String> sVol = col("Volume", c -> c.getValue().sellVolumeProperty(), "#b0156a", Pos.CENTER_RIGHT);
        TableColumn<MarketDepthRow, String> sFlag = col("Flag", c -> c.getValue().sellFlagProperty(), "#b0156a", Pos.CENTER);

        table.getColumns().addAll(bFlag, bVol, bPrice, sPrice, sVol, sFlag);
        return table;
    }

    private TableColumn<MarketDepthRow, String> col(
            String title,
            javafx.util.Callback<TableColumn.CellDataFeatures<MarketDepthRow, String>, javafx.beans.value.ObservableValue<String>> factory,
            String color, Pos align) {
        TableColumn<MarketDepthRow, String> c = new TableColumn<>(title);
        c.setCellValueFactory(factory);
        c.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                    setStyle("");
                } else {
                    setText(item);
                    setAlignment(align);
                    setStyle("-fx-text-fill: " + color + "; -fx-font-size: 10.5px;");
                }
            }
        });
        return c;
    }
}
