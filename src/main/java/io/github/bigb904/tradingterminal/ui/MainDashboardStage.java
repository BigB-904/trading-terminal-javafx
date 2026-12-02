package io.github.bigb904.tradingterminal.ui;

import io.github.bigb904.tradingterminal.model.DummyDataStore;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.util.Objects;

public class MainDashboardStage {

    private static final double DEFAULT_MAIN_WIDTH = 1280;
    private static final double DEFAULT_MAIN_HEIGHT = 760;
    private static final double DEFAULT_HORIZONTAL_DIVIDER = 0.66;
    private static final double DEFAULT_LEFT_VERTICAL_DIVIDER = 0.72;
    private static final double DEFAULT_RIGHT_VERTICAL_DIVIDER = 0.50;

    private final Stage stage;
    private SplitPane mainHorizontalSplit;
    private SplitPane leftVerticalSplit;
    private SplitPane rightVerticalSplit;
    private MessageWindowPane messageWindow;
    private MarketDepthPane depthByOrder;
    private MarketDepthPane depthByPrice;
    private MyWatchesPane myWatchesPane;
    private BorderPane root;
    private boolean fullWatchesMode = false;

    public MainDashboardStage(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        root = new BorderPane();

        messageWindow = new MessageWindowPane();
        depthByOrder = new MarketDepthPane("Market Depth By Order", DummyDataStore.createDepthByOrder(), false);
        depthByPrice = new MarketDepthPane("Market Depth By Price", DummyDataStore.createDepthByPrice(), true);

        PortfolioWatchPane portfolioWatchPane = new PortfolioWatchPane(msg -> messageWindow.logMessage(msg));

        DecimalFormat df = new DecimalFormat("0.00");
        myWatchesPane = new MyWatchesPane(
                msg -> messageWindow.logMessage(msg),
                quote -> {
                    depthByOrder.showQuote(quote, df.format(quote.getLastPrice()));
                    depthByPrice.showQuote(quote, df.format(quote.getLastPrice()));
                },
                portfolioWatchPane
        );

        leftVerticalSplit = new SplitPane(myWatchesPane, messageWindow);
        leftVerticalSplit.setOrientation(Orientation.VERTICAL);

        rightVerticalSplit = new SplitPane(depthByOrder, depthByPrice);
        rightVerticalSplit.setOrientation(Orientation.VERTICAL);

        mainHorizontalSplit = new SplitPane(leftVerticalSplit, rightVerticalSplit);
        mainHorizontalSplit.setOrientation(Orientation.HORIZONTAL);

        root.setTop(buildTopMenuAndToolbar());
        root.setCenter(mainHorizontalSplit);
        root.setBottom(buildBottomStatusBar());

        Scene scene = new Scene(root, DEFAULT_MAIN_WIDTH, DEFAULT_MAIN_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/io/github/bigb904/tradingterminal/terminal.css")).toExternalForm());

        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.R, KeyCombination.CONTROL_DOWN), this::restoreDefaultLayout);
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.O, KeyCombination.ALT_DOWN), () -> OrderHistoryWindow.show(stage));
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.W, KeyCombination.ALT_DOWN), () -> WithdrawalStatementWindow.show(stage));
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.R, KeyCombination.ALT_DOWN), () -> WithdrawalRequestWindow.show(stage, messageWindow::logMessage));
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.F12), this::showFullWatchesView);

        stage.setTitle("Trading Terminal v1.4.0 - Market Monitor (Account: " + LoginStage.DEMO_USER + ")");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();

        restoreDefaultLayout();
    }

    private VBox buildTopMenuAndToolbar() {
        MenuBar menuBar = new MenuBar();

        Menu marketMenu = new Menu("Market Monitor");
        MenuItem watchesItem = new MenuItem("My Watches (F12)");
        watchesItem.setOnAction(e -> showFullWatchesView());
        MenuItem portfolioItem = new MenuItem("Portfolio Watch");
        portfolioItem.setOnAction(e -> {
            showFullWatchesView();
            myWatchesPane.selectPortfolioWatchTab();
        });
        marketMenu.getItems().addAll(watchesItem, portfolioItem);

        Menu reportsMenu = new Menu("Reports");
        MenuItem orderHistItem = new MenuItem("Order History (Alt+O)");
        orderHistItem.setOnAction(e -> OrderHistoryWindow.show(stage));
        MenuItem withdrawStmtItem = new MenuItem("Cash Withdrawal Statement (Alt+W)");
        withdrawStmtItem.setOnAction(e -> WithdrawalStatementWindow.show(stage));
        reportsMenu.getItems().addAll(orderHistItem, withdrawStmtItem);

        Menu servicesMenu = new Menu("Services");
        MenuItem withdrawReqItem = new MenuItem("Cash Withdrawal Request (Alt+R)");
        withdrawReqItem.setOnAction(e -> WithdrawalRequestWindow.show(stage, messageWindow::logMessage));
        servicesMenu.getItems().add(withdrawReqItem);

        Menu toolsMenu = new Menu("Tools");
        MenuItem restoreItem = new MenuItem("Restore Default Layout (Ctrl+R)");
        restoreItem.setOnAction(e -> restoreDefaultLayout());
        MenuItem logoutItem = new MenuItem("Logout / Login Screen");
        logoutItem.setOnAction(e -> new LoginStage(stage, () -> new MainDashboardStage(stage).show()).show());
        toolsMenu.getItems().addAll(restoreItem, new SeparatorMenuItem(), logoutItem);

        menuBar.getMenus().addAll(marketMenu, reportsMenu, servicesMenu, toolsMenu);

        HBox toolbar = new HBox(6);
        toolbar.getStyleClass().add("top-toolbar");
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Button btnWatches = makeToolBtn("My Watches (F12)", e -> {
            showFullWatchesView();
            myWatchesPane.selectFirstProfileTab();
        });
        Button btnPortfolio = makeToolBtn("Portfolio Watch", e -> {
            showFullWatchesView();
            myWatchesPane.selectPortfolioWatchTab();
        });
        Button btnOrders = makeToolBtn("Order History (Alt+O)", e -> OrderHistoryWindow.show(stage));
        Button btnStmt = makeToolBtn("Withdrawal Statement (Alt+W)", e -> WithdrawalStatementWindow.show(stage));
        Button btnReq = makeToolBtn("Withdrawal Request (Alt+R)", e -> WithdrawalRequestWindow.show(stage, messageWindow::logMessage));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnRestore = makeToolBtn("Restore Default (Ctrl+R)", e -> restoreDefaultLayout());
        btnRestore.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f3a6d;");

        toolbar.getChildren().addAll(btnWatches, btnPortfolio, new Separator(Orientation.VERTICAL), btnOrders, btnStmt, btnReq, spacer, btnRestore);
        return new VBox(menuBar, toolbar);
    }

    private Button makeToolBtn(String label, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button btn = new Button(label);
        btn.getStyleClass().add("classic-button");
        btn.setOnAction(action);
        return btn;
    }

    private void showFullWatchesView() {
        fullWatchesMode = true;
        leftVerticalSplit.getItems().remove(myWatchesPane);
        root.setCenter(myWatchesPane);
        messageWindow.logMessage("Switched to Full My Watches / Portfolio View.");
    }

    private void restoreDefaultLayout() {
        if (fullWatchesMode) {
            fullWatchesMode = false;
            if (!leftVerticalSplit.getItems().contains(myWatchesPane)) {
                leftVerticalSplit.getItems().add(0, myWatchesPane);
            }
            root.setCenter(mainHorizontalSplit);
        }
        stage.setWidth(DEFAULT_MAIN_WIDTH);
        stage.setHeight(DEFAULT_MAIN_HEIGHT);
        mainHorizontalSplit.setDividerPositions(DEFAULT_HORIZONTAL_DIVIDER);
        leftVerticalSplit.setDividerPositions(DEFAULT_LEFT_VERTICAL_DIVIDER);
        rightVerticalSplit.setDividerPositions(DEFAULT_RIGHT_VERTICAL_DIVIDER);
        messageWindow.logMessage("Default 4-pane trading layout restored (Ctrl+R).");
    }

    private HBox buildBottomStatusBar() {
        Label conn = new Label("PSX Feed: CONNECTED (Simulated)");
        conn.setStyle("-fx-text-fill: #006600; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label info = new Label("Trading Terminal v1.4.0 | Shortcuts: F12 Watches | Alt+O Orders | Alt+W Statement | Alt+R Request | Ctrl+R Restore Default");
        HBox bar = new HBox(10, conn, spacer, info);
        bar.getStyleClass().add("status-bar");
        return bar;
    }
}
