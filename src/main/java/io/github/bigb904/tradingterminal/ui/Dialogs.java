package io.github.bigb904.tradingterminal.ui;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/** Message boxes that stay on top of the window that opened them. */
public final class Dialogs {
    private Dialogs() {}

    public static void info(Window owner, String header, String text) {
        show(Alert.AlertType.INFORMATION, owner, header, text);
    }

    public static void warn(Window owner, String header, String text) {
        show(Alert.AlertType.WARNING, owner, header, text);
    }

    public static boolean confirm(Window owner, String header, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        if (owner != null) alert.initOwner(owner);
        alert.setHeaderText(header);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    /** The window a node is shown in, or null before it is on screen. */
    public static Window windowOf(Node node) {
        return node.getScene() == null ? null : node.getScene().getWindow();
    }

    private static void show(Alert.AlertType type, Window owner, String header, String text) {
        Alert alert = new Alert(type, text, ButtonType.OK);
        if (owner != null) alert.initOwner(owner);
        alert.setHeaderText(header);
        alert.showAndWait();
    }
}
