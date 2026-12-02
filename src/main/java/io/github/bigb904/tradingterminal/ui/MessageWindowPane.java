package io.github.bigb904.tradingterminal.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class MessageWindowPane extends BorderPane {

    private final ObservableList<String> activityMessages = FXCollections.observableArrayList(
            "PKT 10:35:09 - Lower Lock removed from PAKD, Last Trade Price is 24.42",
            "PKT 10:40:41 - CEPB at Lower Lock now, Last Trade Price is 14.80",
            "PKT 10:40:46 - Lower Lock removed from CEPB, Last Trade Price is 14.80",
            "PKT 10:41:47 - CEPB at Lower Lock now, Last Trade Price is 14.80",
            "PKT 10:41:54 - Lower Lock removed from CEPB, Last Trade Price is 14.80",
            "PKT 10:42:03 - Lower Lock removed from CEPB, Last Trade Price is 14.80"
    );

    private final ObservableList<String> orderMessages = FXCollections.observableArrayList(
            "PKT 10:30:12 - Connected to PSX Order Routing Gateway (REG Market).",
            "PKT 10:38:22 - Account CKHI000 margin verification completed."
    );

    private final ObservableList<String> announcementMessages = FXCollections.observableArrayList(
            "PKT 09:30:00 - PSX Regular Market Session Opened.",
            "PKT 10:15:00 - ENGRO Board Meeting scheduled for quarterly financial review."
    );

    private final ObservableList<String> newsMessages = FXCollections.observableArrayList(
            "PKT 10:05:11 - KSE-100 Index trading volume crosses 45M shares in early trade.",
            "PKT 10:28:40 - Cement sector dispatches rise 6.4% MoM."
    );

    private final DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");

    public MessageWindowPane() {
        setStyle("-fx-border-color: #8fa3bc; -fx-border-width: 1; -fx-background-color: #dfe4ec;");

        HBox header = new HBox();
        header.getStyleClass().add("pane-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Message Window");
        title.getStyleClass().add("pane-header-title");
        header.getChildren().add(title);
        setTop(header);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(
                makeTab("Activity", activityMessages),
                makeTab("Orders", orderMessages),
                makeTab("Announcements", announcementMessages),
                makeTab("News", newsMessages),
                makeTab("Broker", FXCollections.observableArrayList("PKT 09:15:00 - Welcome to Trading Terminal v1.4.0 (demo, sample data).")),
                makeTab("Board Meetings", FXCollections.observableArrayList("PKT 09:45:00 - OGDC Board Meeting notice published.")),
                makeTab("Alerts", FXCollections.observableArrayList("PKT 10:41:00 - Price alert active for ANL @ 4.49.")),
                makeTab("Margin Calls", FXCollections.observableArrayList("No active margin calls for Account CKHI000.")),
                makeTab("RSS", FXCollections.observableArrayList("PSX Live Feed RSS synchronized."))
        );
        setCenter(tabs);
    }

    public void logMessage(String message) {
        String stamped = "PKT " + LocalTime.now().format(timeFmt) + " - " + message;
        activityMessages.add(stamped);
        orderMessages.add(stamped);
    }

    private Tab makeTab(String name, ObservableList<String> items) {
        ListView<String> lv = new ListView<>(items);
        lv.getStyleClass().add("message-list");
        // keep the newest message in view
        items.addListener((javafx.collections.ListChangeListener<String>) change -> lv.scrollTo(items.size() - 1));
        return new Tab(name, lv);
    }
}
