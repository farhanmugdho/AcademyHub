import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Login extends Application {

    private Stage primaryStage;

    private final Map<String, Integer> failedAttempts =
            new HashMap<>();

    private final Map<String, LocalDateTime> lockedUntil =
            new HashMap<>();

    private final Map<String, String> accounts = Map.of(
        "admin", "Admin123",
        "coach", "Coach123",
        "player", "Player123",
        "parent", "Parent123"
    );

    @Override
    public void start(Stage stage) {

        primaryStage = stage;
        showLoginPage();
    }

    private void showLoginPage() {

        Label brand = new Label("ACADEMY HUB");
        brand.setStyle(
            "-fx-font-size: 32px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #60a5fa;"
        );

        Label subtitle = new Label(
            "Sports Performance & Management System"
        );
        subtitle.setStyle("-fx-text-fill: #94a3b8;");

        Label heading = new Label("Welcome Back");
        heading.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-text-fill: white;"
        );

        ComboBox<String> role = new ComboBox<>();

        role.getItems().addAll(
            "Administrator",
            "Coach",
            "Player",
            "Parent"
        );

        role.setPromptText("Select Account Type");
        role.setMaxWidth(Double.MAX_VALUE);

        TextField username = new TextField();
        username.setPromptText("Enter Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Enter Password");

        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Enter Password");

        visiblePassword.textProperty()
            .bindBidirectional(password.textProperty());

        visiblePassword.setVisible(false);
        visiblePassword.setManaged(false);

        CheckBox showPassword = new CheckBox("Show Password");
        showPassword.setStyle("-fx-text-fill: white;");

        showPassword.setOnAction(event -> {

            boolean show = showPassword.isSelected();

            password.setVisible(!show);
            password.setManaged(!show);

            visiblePassword.setVisible(show);
            visiblePassword.setManaged(show);
        });

        StackPane passwordContainer = new StackPane(
            password, visiblePassword
        );

        Label message = new Label();
        message.setWrapText(true);

        Button loginButton = new Button("SIGN IN");

        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);

        loginButton.setStyle(
            "-fx-background-color: #2563eb;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 14px;" +
            "-fx-background-radius: 8px;"
        );

        loginButton.setOnAction(event -> {

            String user = username.getText().trim();
            String pass = password.getText();
            String selectedRole = role.getValue();

            if (user.isEmpty() || pass.isEmpty()
                    || selectedRole == null) {

                showError(message, "Complete all fields.");
                return;
            }

            LocalDateTime lockTime = lockedUntil.get(user);

            if (lockTime != null) {

                if (LocalDateTime.now().isBefore(lockTime)) {

                    showError(message,
                        "Account temporarily locked.");
                    return;
                }

                lockedUntil.remove(user);
                failedAttempts.remove(user);
            }

            if (authenticate(user, pass, selectedRole)) {

                failedAttempts.remove(user);

                logActivity(user, "LOGIN SUCCESS");

                openDashboard(user, selectedRole);

            } else {

                int attempts = failedAttempts.merge(
                    user, 1, Integer::sum
                );

                logActivity(user, "LOGIN FAILED");

                if (attempts >= 5) {

                    lockedUntil.put(
                        user,
                        LocalDateTime.now().plusMinutes(5)
                    );

                    showError(message,
                        "Account locked for 5 minutes.");

                } else {

                    showError(message,
                        "Invalid credentials. Remaining attempts: "
                        + (5 - attempts));
                }

                password.clear();
            }
        });

        VBox loginForm = new VBox(
            16,
            brand,
            subtitle,
            heading,
            role,
            username,
            passwordContainer,
            showPassword,
            loginButton,
            message
        );

        loginForm.setAlignment(Pos.CENTER);
        loginForm.setPadding(new Insets(35));
        loginForm.setMaxWidth(420);

        loginForm.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-background-radius: 18px;"
        );

        StackPane root = new StackPane(loginForm);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #0f172a;");

        primaryStage.setTitle("Academy Hub | Login");
        primaryStage.setScene(new Scene(root, 600, 650));
        primaryStage.show();
    }

    private boolean authenticate(
            String username,
            String password,
            String role) {

        String expectedRole = switch (username) {

            case "admin" -> "Administrator";
            case "coach" -> "Coach";
            case "player" -> "Player";
            case "parent" -> "Parent";
            default -> "";
        };

        return accounts.containsKey(username)
            && accounts.get(username).equals(password)
            && expectedRole.equals(role);
    }

    private void showError(Label label, String message) {

        label.setText(message);
        label.setStyle("-fx-text-fill: #f87171;");
    }

    private void logActivity(String username, String action) {

        System.out.println(
            LocalDateTime.now()
            + " | " + username
            + " | " + action
        );
    }

    private void openDashboard(String username, String role) {

        Label welcome = new Label("Welcome, " + username);

        Label dashboard = new Label(role + " Dashboard");

        Button logout = new Button("Logout");

        logout.setOnAction(event -> {

            logActivity(username, "LOGOUT");
            showLoginPage();
        });

        VBox layout = new VBox(
            20, welcome, dashboard, logout
        );

        layout.setAlignment(Pos.CENTER);

        primaryStage.setScene(
            new Scene(layout, 1200, 750)
        );

        primaryStage.setTitle("Academy Hub | " + role);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
