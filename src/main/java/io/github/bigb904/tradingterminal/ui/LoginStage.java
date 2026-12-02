package io.github.bigb904.tradingterminal.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.*;

/**
 * Login with a partial-password challenge: the user types only four randomly
 * chosen characters of the password, so the whole password is never typed.
 */
public class LoginStage {
    public static final String DEMO_USER = "CKHI000";
    public static final String DEMO_PASSWORD = "qaZs12qG";
    private static final int BOX_COUNT = 10;
    private static final int CHALLENGE_SIZE = 4;

    private final Stage stage;
    private final Runnable onLoginSuccess;
    private final Random random = new Random();

    private final TextField[] pwdBoxes = new TextField[BOX_COUNT];
    private int[] challengeIndices = new int[0];
    private Label challengeLabel;
    private Label errorLabel;
    private TextField userIdField;

    public LoginStage(Stage stage, Runnable onLoginSuccess) {
        this.stage = stage;
        this.onLoginSuccess = onLoginSuccess;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("login-root");

        HBox topStrip = new HBox(8);
        topStrip.getStyleClass().add("xp-header-bar");
        topStrip.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = new Label("Trading Terminal v1.4.0");
        titleLbl.getStyleClass().add("xp-header-title");
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        Button demoFillBtn = new Button("Auto-Fill Demo");
        demoFillBtn.setStyle("-fx-font-size: 9.5px; -fx-padding: 1 6 1 6; -fx-background-color: #dce8f8; -fx-border-color: #164999;");
        demoFillBtn.setOnAction(e -> autoFillDemoCredentials());
        topStrip.getChildren().addAll(titleLbl, topSpacer, demoFillBtn);
        root.setTop(topStrip);

        HBox centerContent = new HBox(20);
        centerContent.setPadding(new Insets(16, 22, 12, 22));
        centerContent.setAlignment(Pos.TOP_LEFT);

        VBox leftCol = new VBox(10);
        leftCol.setPrefWidth(390);

        HBox logoRow = new HBox(BrandingHelper.createAppLogo());
        logoRow.setPadding(new Insets(0, 0, 4, 58));

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);

        Label userIdLbl = new Label("User ID");
        userIdField = new TextField();
        userIdField.setPromptText("e.g. " + DEMO_USER);
        userIdField.setPrefWidth(138);

        Button forgotBtn = new Button("Forgot Password?");
        forgotBtn.getStyleClass().add("classic-button");
        forgotBtn.setPrefWidth(130);
        forgotBtn.setOnAction(e -> showForgotPasswordDialog());

        HBox userIdControls = new HBox(8, userIdField, forgotBtn);
        userIdControls.setAlignment(Pos.CENTER_LEFT);

        formGrid.add(userIdLbl, 0, 0);
        formGrid.add(userIdControls, 1, 0);

        Label pwdLbl = new Label("Password");
        HBox pwdBoxRow = new HBox(4);
        pwdBoxRow.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < BOX_COUNT; i++) {
            final int index = i;
            TextField box = new TextField();
            box.setPrefSize(22, 24);
            box.setMinSize(22, 24);
            box.setMaxSize(22, 24);
            box.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.length() > 1) {
                    box.setText(newVal.substring(newVal.length() - 1));
                } else if (newVal.length() == 1) {
                    focusNeighbourActiveBox(index, +1);
                }
            });
            box.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.BACK_SPACE && box.getText().isEmpty()) {
                    focusNeighbourActiveBox(index, -1);
                }
            });
            pwdBoxes[i] = box;
            pwdBoxRow.getChildren().add(box);
        }

        formGrid.add(pwdLbl, 0, 1);
        formGrid.add(pwdBoxRow, 1, 1);

        challengeLabel = new Label();
        challengeLabel.setPadding(new Insets(0, 0, 0, 62));
        challengeLabel.setStyle("-fx-text-fill: #222222; -fx-font-size: 11px;");

        errorLabel = new Label("Invalid login credentials!");
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setPadding(new Insets(2, 0, 2, 62));
        errorLabel.setVisible(false);   // shown only after a failed attempt

        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().add("classic-button");
        loginBtn.setPrefWidth(78);
        loginBtn.setDefaultButton(true);
        loginBtn.setOnAction(e -> handleLogin());

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("classic-button");
        cancelBtn.setPrefWidth(78);
        cancelBtn.setOnAction(e -> stage.close());

        HBox btnRow = new HBox(10, loginBtn, cancelBtn);
        btnRow.setPadding(new Insets(4, 0, 4, 155));

        VBox exampleSection = buildExampleSection();
        exampleSection.setPadding(new Insets(6, 0, 0, 62));

        leftCol.getChildren().addAll(logoRow, formGrid, challengeLabel, errorLabel, btnRow, exampleSection);

        VBox rightCol = new VBox(BrandingHelper.createDemoBadge());
        rightCol.setAlignment(Pos.CENTER_RIGHT);
        rightCol.setPadding(new Insets(24, 0, 0, 0));
        HBox.setHgrow(rightCol, Priority.ALWAYS);

        centerContent.getChildren().addAll(leftCol, rightCol);
        root.setCenter(centerContent);
        root.setBottom(BrandingHelper.createFooter());

        newChallenge();

        Scene scene = new Scene(root, 645, 365);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/io/github/bigb904/tradingterminal/terminal.css")).toExternalForm());
        stage.setTitle("Trading Terminal v1.4.0 - Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        userIdField.requestFocus();
    }

    /** Picks four new password positions, all within the password's length. */
    private void newChallenge() {
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < DEMO_PASSWORD.length(); i++) positions.add(i);
        Collections.shuffle(positions, random);
        challengeIndices = positions.subList(0, CHALLENGE_SIZE).stream().mapToInt(Integer::intValue).sorted().toArray();

        Set<Integer> active = new HashSet<>();
        for (int idx : challengeIndices) active.add(idx);
        for (int i = 0; i < BOX_COUNT; i++) {
            TextField box = pwdBoxes[i];
            box.setText("");
            box.getStyleClass().removeAll("pwd-box-active", "pwd-box-disabled");
            box.setDisable(!active.contains(i));
            box.getStyleClass().add(active.contains(i) ? "pwd-box-active" : "pwd-box-disabled");
        }
        challengeLabel.setText(String.format("Please enter the %s, %s, %s & %s characters of your password.",
                ordinal(challengeIndices[0] + 1), ordinal(challengeIndices[1] + 1),
                ordinal(challengeIndices[2] + 1), ordinal(challengeIndices[3] + 1)));
    }

    static String ordinal(int n) {
        int mod100 = n % 100;
        if (mod100 >= 11 && mod100 <= 13) return n + "th";
        switch (n % 10) {
            case 1: return n + "st";
            case 2: return n + "nd";
            case 3: return n + "rd";
            default: return n + "th";
        }
    }

    private void focusNeighbourActiveBox(int currentIndex, int direction) {
        for (int k = 0; k < challengeIndices.length; k++) {
            int idx = challengeIndices[direction > 0 ? k : challengeIndices.length - 1 - k];
            if (direction > 0 ? idx > currentIndex : idx < currentIndex) {
                pwdBoxes[idx].requestFocus();
                return;
            }
        }
    }

    private void autoFillDemoCredentials() {
        userIdField.setText(DEMO_USER);
        for (int idx : challengeIndices) {
            pwdBoxes[idx].setText(String.valueOf(DEMO_PASSWORD.charAt(idx)));
        }
        errorLabel.setVisible(false);
    }

    /** True when the user ID and the requested password characters are right. */
    static boolean credentialsMatch(String userId, int[] indices, String[] entered) {
        if (userId == null || !userId.trim().equalsIgnoreCase(DEMO_USER)) return false;
        for (int k = 0; k < indices.length; k++) {
            String ch = entered[k];
            if (ch == null || ch.length() != 1 || ch.charAt(0) != DEMO_PASSWORD.charAt(indices[k])) return false;
        }
        return true;
    }

    private void handleLogin() {
        String[] entered = new String[challengeIndices.length];
        for (int k = 0; k < challengeIndices.length; k++) entered[k] = pwdBoxes[challengeIndices[k]].getText();
        if (credentialsMatch(userIdField.getText(), challengeIndices, entered)) {
            errorLabel.setVisible(false);
            onLoginSuccess.run();
        } else {
            errorLabel.setVisible(true);
            newChallenge();   // a failed attempt asks for different characters next time
        }
    }

    private VBox buildExampleSection() {
        Label exLine1 = new Label("Example: if your password is q a Z s 1 2 q G, you type only");
        Label exLine2 = new Label("the characters asked for, in the white boxes.");
        exLine1.setStyle("-fx-font-size: 10.5px;");
        exLine2.setStyle("-fx-font-size: 10.5px;");

        HBox miniBoxes = new HBox(5);
        HBox miniLetters = new HBox(5);
        String[] sampleChars = {"q", "a", "Z", "s", "1", "2", "q", "G", "", ""};
        Set<Integer> whitePositions = Set.of(1, 3, 5, 6);

        for (int i = 0; i < BOX_COUNT; i++) {
            Label cell = new Label(whitePositions.contains(i) ? sampleChars[i] : "");
            cell.setPrefSize(18, 18);
            cell.setAlignment(Pos.CENTER);
            cell.setStyle(whitePositions.contains(i)
                    ? "-fx-background-color: white; -fx-border-color: #9e9c91; -fx-font-size: 10px;"
                    : "-fx-background-color: #e4e2d5; -fx-border-color: #b5b3a6; -fx-font-size: 10px;");
            miniBoxes.getChildren().add(cell);

            Label letter = new Label(sampleChars[i]);
            letter.setPrefSize(18, 14);
            letter.setAlignment(Pos.CENTER);
            letter.setStyle(whitePositions.contains(i) ? "-fx-font-weight: bold; -fx-font-size: 10px;" : "-fx-font-size: 10px;");
            miniLetters.getChildren().add(letter);
        }
        return new VBox(3, exLine1, exLine2, miniBoxes, miniLetters);
    }

    private void showForgotPasswordDialog() {
        Stage dialog = new Stage();
        dialog.initOwner(stage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Forgot Password");
        dialog.setResizable(false);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("login-root");

        HBox header = new HBox(new Label("Forgot Password"));
        header.getStyleClass().add("xp-header-bar");
        ((Label) header.getChildren().get(0)).getStyleClass().add("xp-header-title");
        root.setTop(header);

        HBox body = new HBox(20);
        body.setPadding(new Insets(18, 22, 16, 22));

        VBox left = new VBox(14);
        HBox logo = new HBox(BrandingHelper.createAppLogo());
        logo.setPadding(new Insets(0, 0, 0, 56));

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        TextField uidField = new TextField();
        uidField.setPrefWidth(190);
        TextField emailField = new TextField();
        emailField.setPrefWidth(190);

        grid.add(new Label("User ID"), 0, 0);
        grid.add(uidField, 1, 0);
        grid.add(new Label("Email Address"), 0, 1);
        grid.add(emailField, 1, 1);

        Button okBtn = new Button("OK");
        okBtn.getStyleClass().add("classic-button");
        okBtn.setPrefWidth(72);
        okBtn.setDefaultButton(true);
        okBtn.setOnAction(ev -> {
            String email = emailField.getText().trim();
            if (uidField.getText().trim().isEmpty() || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                Dialogs.warn(dialog, "Validation Error", "Please enter a valid User ID and Email Address.");
            } else {
                Dialogs.info(dialog, "Password Reset",
                        "In a real terminal a password reset link would now be emailed to " + email
                                + ".\nThis demo doesn't send email. Use the Auto-Fill Demo button to log in.");
                dialog.close();
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("classic-button");
        cancelBtn.setPrefWidth(72);
        cancelBtn.setOnAction(ev -> dialog.close());

        HBox actions = new HBox(12, okBtn, cancelBtn);
        actions.setPadding(new Insets(4, 0, 0, 115));

        left.getChildren().addAll(logo, grid, actions);

        VBox right = new VBox(BrandingHelper.createDemoBadge());
        right.setAlignment(Pos.TOP_RIGHT);
        right.setPadding(new Insets(26, 0, 0, 0));
        HBox.setHgrow(right, Priority.ALWAYS);

        body.getChildren().addAll(left, right);
        root.setCenter(body);
        root.setBottom(BrandingHelper.createFooter());

        Scene dialogScene = new Scene(root, 560, 290);
        dialogScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/io/github/bigb904/tradingterminal/terminal.css")).toExternalForm());
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }
}
