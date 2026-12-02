package io.github.bigb904.tradingterminal.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;

/** Logo, demo badge and footer shared by the login and password dialogs. */
public class BrandingHelper {

    /** Three rising bars with a trend line, above the app name. */
    public static VBox createAppLogo() {
        Pane emblem = new Pane();
        emblem.setPrefSize(40, 30);
        emblem.setMinSize(40, 30);

        double[][] bars = {{4, 18, 8, 12}, {16, 10, 8, 20}, {28, 3, 8, 27}};
        String[] colors = {"#7fa7d9", "#3f78c4", "#1d4f91"};
        for (int i = 0; i < bars.length; i++) {
            Rectangle bar = new Rectangle(bars[i][0], bars[i][1], bars[i][2], bars[i][3]);
            bar.setFill(Color.web(colors[i]));
            emblem.getChildren().add(bar);
        }
        Polyline trend = new Polyline(0, 24, 12, 16, 24, 12, 38, 2);
        trend.setStroke(Color.web("#e0782f"));
        trend.setStrokeWidth(2);
        emblem.getChildren().add(trend);

        Label title = new Label("TRADING TERMINAL");
        title.getStyleClass().add("brand-title");

        VBox box = new VBox(3, emblem, title);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /** Makes it obvious on the login screen that this is a demo, not a real broker. */
    public static VBox createDemoBadge() {
        Label title = new Label("DEMO");
        title.getStyleClass().add("brand-badge-title");
        Label subtitle = new Label("SAMPLE DATA ONLY");
        subtitle.getStyleClass().add("brand-badge-sub");
        Label note = new Label("No real accounts, orders or money");
        note.setStyle("-fx-font-size: 9.5px; -fx-text-fill: #555555;");

        VBox box = new VBox(1, title, subtitle, note);
        box.setAlignment(Pos.CENTER_RIGHT);
        return box;
    }

    public static HBox createFooter() {
        HBox footer = new HBox();
        footer.setPadding(new Insets(6, 12, 6, 12));
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setStyle("-fx-border-color: #cccccc transparent transparent transparent; -fx-border-width: 1; -fx-background-color: #f7f8fa;");

        Label left = new Label("JavaFX demo · Software Design and Architecture");
        left.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #1d4f91;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label right = new Label("Market data is a 2011 sample, not a live feed.");
        right.setStyle("-fx-font-size: 9.5px; -fx-font-style: italic; -fx-text-fill: #333333;");

        footer.getChildren().addAll(left, spacer, right);
        return footer;
    }
}
