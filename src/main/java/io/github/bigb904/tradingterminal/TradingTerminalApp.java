package io.github.bigb904.tradingterminal;

import io.github.bigb904.tradingterminal.ui.LoginStage;
import io.github.bigb904.tradingterminal.ui.MainDashboardStage;
import javafx.application.Application;
import javafx.stage.Stage;

public class TradingTerminalApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        LoginStage loginStage = new LoginStage(primaryStage, () -> {
            MainDashboardStage dashboard = new MainDashboardStage(primaryStage);
            dashboard.show();
        });
        loginStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
