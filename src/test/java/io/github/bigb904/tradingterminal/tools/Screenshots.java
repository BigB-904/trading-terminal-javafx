package io.github.bigb904.tradingterminal.tools;

import io.github.bigb904.tradingterminal.model.MarketQuote;
import io.github.bigb904.tradingterminal.ui.LoginStage;
import io.github.bigb904.tradingterminal.ui.MainDashboardStage;
import io.github.bigb904.tradingterminal.ui.OrderHistoryWindow;
import io.github.bigb904.tradingterminal.ui.WithdrawalRequestWindow;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TableView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Regenerates the README screenshots in docs/. Opens each screen briefly,
 * saves a snapshot of it and exits. Run it from the project folder with the
 * test classpath, for example from an IDE.
 */
public final class Screenshots {
    private static final Deque<Runnable> steps = new ArrayDeque<>();

    public static void main(String[] args) {
        File outDir = new File(args.length > 0 ? args[0] : "docs");
        outDir.mkdirs();
        Platform.startup(() -> {
            Stage login = new Stage();
            Stage dashboard = new Stage();
            steps.add(() -> new LoginStage(login, () -> {}).show());
            steps.add(() -> save(login.getScene(), new File(outDir, "login.png")));
            steps.add(() -> { login.close(); new MainDashboardStage(dashboard).show(); });
            steps.add(() -> {
                // select OGDC so the depth panes show its book
                for (Node n : dashboard.getScene().getRoot().lookupAll(".table-view")) {
                    if (n instanceof TableView<?> table && shown(table) && !table.getItems().isEmpty()
                            && table.getItems().get(0) instanceof MarketQuote) {
                        table.getSelectionModel().select(2);
                        break;
                    }
                }
            });
            steps.add(() -> save(dashboard.getScene(), new File(outDir, "dashboard.png")));
            steps.add(() -> WithdrawalRequestWindow.show(dashboard, msg -> {}));
            steps.add(() -> save(windowTitled("Cash Withdrawal Request"), new File(outDir, "withdrawal-request.png")));
            steps.add(() -> OrderHistoryWindow.show(dashboard));
            steps.add(() -> save(windowTitled("Order History"), new File(outDir, "order-history.png")));
            steps.add(() -> { Platform.exit(); System.exit(0); });
            next();
        });
    }

    private static void next() {
        Runnable step = steps.poll();
        if (step == null) return;
        step.run();
        PauseTransition pause = new PauseTransition(Duration.millis(900));
        pause.setOnFinished(e -> next());
        pause.play();
    }

    /** True when the node and all its parents are visible (hidden tabs are not). */
    private static boolean shown(Node node) {
        for (Node n = node; n != null; n = n.getParent()) {
            if (!n.isVisible()) return false;
        }
        return true;
    }

    private static Scene windowTitled(String title) {
        for (Window w : Window.getWindows()) {
            if (w instanceof Stage s && title.equals(s.getTitle())) return s.getScene();
        }
        throw new IllegalStateException("No window titled " + title);
    }

    private static void save(Scene scene, File file) {
        WritableImage image = scene.snapshot(null);
        int w = (int) image.getWidth(), h = (int) image.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        PixelReader reader = image.getPixelReader();
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                out.setRGB(x, y, reader.getArgb(x, y));
        try {
            ImageIO.write(out, "png", file);
            System.out.println("saved " + file + " (" + w + "x" + h + ")");
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}
