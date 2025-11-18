package org.example.bank;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class BankApp extends Application {

    private BankInterface bank;
    private String currentUser;

    private Stage mainStage;
    private TextArea logArea = new TextArea();

    @Override
    public void start(Stage stage) throws Exception {
        this.mainStage = stage;
        bank = BankClient.connect();

        showLoginUI();
        stage.setTitle("eBanking RMI");
        stage.show();
    }

    /* ----------------------------------------------------------
     *                      LOGIN SCREEN
     * ---------------------------------------------------------- */
    private void showLoginUI() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("🔐 eBanking RMI");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Tên đăng nhập");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mật khẩu");

        Button loginBtn = new Button("Đăng nhập");
        Button registerBtn = new Button("Đăng ký");

        loginBtn.setPrefWidth(200);
        registerBtn.setPrefWidth(200);

        loginBtn.setOnAction(e -> login(usernameField.getText(), passwordField.getText()));
        registerBtn.setOnAction(e -> register(usernameField.getText(), passwordField.getText()));

        root.getChildren().addAll(title, usernameField, passwordField, loginBtn, registerBtn, logArea);
        mainStage.setScene(new Scene(root, 420, 400));
    }

    /* ----------------------------------------------------------
     *                       MAIN MENU
     * ---------------------------------------------------------- */
    private void showMainMenu() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("💳 Xin chào: " + currentUser);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Button depositBtn = new Button("💰 Nạp tiền");
        Button withdrawBtn = new Button("💸 Rút tiền");
        Button transferBtn = new Button("🔄 Chuyển khoản");
        Button balanceBtn = new Button("📊 Vấn tin số dư");

        depositBtn.setPrefWidth(230);
        withdrawBtn.setPrefWidth(230);
        transferBtn.setPrefWidth(230);
        balanceBtn.setPrefWidth(230);

        depositBtn.setOnAction(e -> showDepositUI());
        withdrawBtn.setOnAction(e -> showWithdrawUI());
        transferBtn.setOnAction(e -> showTransferUI());
        balanceBtn.setOnAction(e -> checkBalance());

        root.getChildren().addAll(title, depositBtn, withdrawBtn, transferBtn, balanceBtn, logArea);
        mainStage.setScene(new Scene(root, 420, 450));
    }

    /* ----------------------------------------------------------
     *                       DEPOSIT UI
     * ---------------------------------------------------------- */
    private void showDepositUI() {
        VBox root = createForm("💰 Nạp tiền", "Số tiền");

        TextField amount = (TextField) root.lookup("#amount");

        Button confirm = new Button("Xác nhận");
        confirm.setOnAction(e -> {
            try {
                bank.deposit(currentUser, Double.parseDouble(amount.getText()));
                showMessage("✔ Nạp thành công!");
            } catch (Exception ex) {
                showMessage(ex.getMessage());
            }
        });

        root.getChildren().add(confirm);
        mainStage.setScene(new Scene(root, 420, 350));
    }

    /* ----------------------------------------------------------
     *                       WITHDRAW UI
     * ---------------------------------------------------------- */
    private void showWithdrawUI() {
        VBox root = createForm("💸 Rút tiền", "Số tiền");

        TextField amount = (TextField) root.lookup("#amount");

        Button confirm = new Button("Rút tiền");
        confirm.setOnAction(e -> {
            try {
                bank.withdraw(currentUser, Double.parseDouble(amount.getText()));
                showMessage("✔ Rút thành công!");
            } catch (Exception ex) {
                showMessage(ex.getMessage());
            }
        });

        root.getChildren().add(confirm);
        mainStage.setScene(new Scene(root, 420, 350));
    }

    /* ----------------------------------------------------------
     *                     TRANSFER UI
     * ---------------------------------------------------------- */
    private void showTransferUI() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("🔄 Chuyển khoản");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField target = new TextField();
        target.setPromptText("Tài khoản nhận");

        TextField amount = new TextField();
        amount.setPromptText("Số tiền");

        amount.setId("amount");

        Button confirm = new Button("Chuyển tiền");
        confirm.setOnAction(e -> {
            try {
                boolean ok = bank.transfer(currentUser, target.getText(), Double.parseDouble(amount.getText()));
                showMessage(ok ? "✔ Thành công!" : "❌ Lỗi!");
            } catch (Exception ex) {
                showMessage(ex.getMessage());
            }
        });

        Button back = new Button("⬅ Quay lại");
        back.setOnAction(e -> showMainMenu());

        root.getChildren().addAll(title, target, amount, confirm, back);
        mainStage.setScene(new Scene(root, 420, 400));
    }

    /* ----------------------------------------------------------
     *                     BALANCE CHECK
     * ---------------------------------------------------------- */
    private void checkBalance() {
        try {
            double bal = bank.getBalance(currentUser);
            showMessage("💰 Số dư: " + bal);
        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    /* ----------------------------------------------------------
     *                    LOGIN & REGISTER LOGIC
     * ---------------------------------------------------------- */
    private void login(String username, String password) {
        try {
            if (bank.login(username, password)) {
                currentUser = username;
                bank.registerCallback(username, new ClientCallbackImpl(this));
                showMainMenu();
            } else {
                showMessage("❌ Sai tài khoản hoặc mật khẩu!");
            }
        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    private void register(String username, String password) {
        try {
            if (bank.register(username, password)) {
                showMessage("✔ Đăng ký thành công!");
            } else {
                showMessage("⚠ Tài khoản đã tồn tại!");
            }
        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    /* ----------------------------------------------------------
     *               COMMON FORM FOR MONEY ACTIONS
     * ---------------------------------------------------------- */
    private VBox createForm(String titleTxt, String amountLabel) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label title = new Label(titleTxt);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField amount = new TextField();
        amount.setPromptText(amountLabel);
        amount.setId("amount");

        Button back = new Button("⬅ Quay lại");
        back.setOnAction(e -> showMainMenu());

        root.getChildren().addAll(title, amount, back);
        return root;
    }

    public void showMessage(String msg) {
        logArea.appendText(msg + "\n");
    }

    public static void main(String[] args) {
        launch();
    }
}
