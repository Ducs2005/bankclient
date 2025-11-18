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

        logArea.setEditable(false);
        logArea.setPrefHeight(120);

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
        mainStage.setScene(new Scene(root, 420, 430));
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
     *                    DEPOSIT UI
     * ---------------------------------------------------------- */
    private void showDepositUI() {
        VBox root = createForm("💰 Nạp tiền", "Số tiền");

        TextField amount = (TextField) root.lookup("#amount");

        Button confirm = new Button("Xác nhận");
        confirm.setOnAction(e -> {
            if (validateMoney(amount.getText())) {
                try {
                    double money = Double.parseDouble(amount.getText());
                    bank.deposit(currentUser, money);
                    log("Nạp " + money + " thành công");
                    showMessage("✔ Nạp thành công!");
                } catch (Exception ex) {
                    showMessage(ex.getMessage());
                }
            }
        });

        root.getChildren().add(1, confirm);
        mainStage.setScene(new Scene(root, 420, 350));
    }

    /* ----------------------------------------------------------
     *                     WITHDRAW UI
     * ---------------------------------------------------------- */
    private void showWithdrawUI() {
        VBox root = createForm("💸 Rút tiền", "Số tiền");

        TextField amount = (TextField) root.lookup("#amount");

        Button confirm = new Button("Rút tiền");
        confirm.setOnAction(e -> {
            if (validateMoney(amount.getText())) {
                try {
                    double money = Double.parseDouble(amount.getText());
                    boolean ok = bank.withdraw(currentUser, money);
                    if (ok) {
                        log("Rút " + money + " thành công");
                        showMessage("✔ Rút thành công!");
                    } else {
                        showMessage("❌ Số dư không đủ!");
                    }
                } catch (Exception ex) {
                    showMessage(ex.getMessage());
                }
            }
        });

        root.getChildren().add(1, confirm);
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

        Button confirm = new Button("Chuyển tiền");
        confirm.setOnAction(e -> {
            if (!validateUsername(target.getText())) return;
            if (!validateMoney(amount.getText())) return;

            try {
                double money = Double.parseDouble(amount.getText());
                int result = bank.transfer(currentUser, target.getText(), money);

                log("Chuyển " + money + " đến " + target.getText());

                switch (result) {
                    case 1:
                        showMessage("✔ Chuyển thành công!");
                        break;
                    case -1:
                        showMessage("❌ Tài khoản nhận không tồn tại!");
                        break;
                    case -2:
                        showMessage("❌ Số dư không đủ để chuyển!");
                        break;
                    default:
                        showMessage("⚠ Lỗi không xác định!");
                }

            } catch (Exception ex) {
                showMessage(ex.getMessage());
            }
        });


        Button back = new Button("⬅ Quay lại");
        back.setOnAction(e -> showMainMenu());

        root.getChildren().addAll(title, target, amount, confirm, back, logArea);
        mainStage.setScene(new Scene(root, 420, 420));
    }

    /* ----------------------------------------------------------
     *                     BALANCE CHECK
     * ---------------------------------------------------------- */
    private void checkBalance() {
        try {
            double bal = bank.getBalance(currentUser);
            log("Vấn tin số dư: " + bal);
            showMessage("💰 Số dư hiện tại: " + bal);
        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    /* ----------------------------------------------------------
     *                    LOGIN & REGISTER
     * ---------------------------------------------------------- */
    private void login(String username, String password) {
        if (!validateUsername(username)) return;
        if (password.isEmpty()) {
            showMessage("⚠ Mật khẩu không được để trống!");
            return;
        }

        try {
            if (bank.login(username, password)) {
                currentUser = username;
                bank.registerCallback(username, new ClientCallbackImpl(this));
                log("Đăng nhập thành công: " + username);
                showMainMenu();
            } else {
                showMessage("❌ Sai tài khoản hoặc mật khẩu!");
            }
        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    private void register(String username, String password) {
        if (!validateUsername(username)) return;
        if (password.isEmpty()) {
            showMessage("⚠ Mật khẩu không được để trống!");
            return;
        }

        try {
            if (bank.register(username, password)) {
                log("Đăng ký tài khoản: " + username);
                showMessage("✔ Đăng ký thành công!");
            } else {
                showMessage("⚠ Tài khoản đã tồn tại!");
            }
        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    /* ----------------------------------------------------------
     *                     COMMON FORM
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

        root.getChildren().addAll(title, amount, back, logArea);
        return root;
    }

    /* ----------------------------------------------------------
     *                     VALIDATION
     * ---------------------------------------------------------- */
    private boolean validateMoney(String txt) {
        if (txt.isEmpty()) {
            showMessage("⚠ Số tiền không được để trống!");
            return false;
        }
        try {
            double val = Double.parseDouble(txt);
            if (val <= 0) {
                showMessage("⚠ Số tiền phải lớn hơn 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            showMessage("⚠ Vui lòng nhập số!");
            return false;
        }
        return true;
    }

    private boolean validateUsername(String user) {
        if (user.isEmpty()) {
            showMessage("⚠ Tên đăng nhập không được để trống!");
            return false;
        }
        if (user.contains(" ")) {
            showMessage("⚠ Tài khoản không được có khoảng trắng!");
            return false;
        }
        return true;
    }

    /* ----------------------------------------------------------
     *                       LOG HELPER
     * ---------------------------------------------------------- */
    private void log(String msg) {
        logArea.appendText("[LOG] " + msg + "\n");
    }

    public void showMessage(String msg) {
        logArea.appendText(msg + "\n");
    }

    public static void main(String[] args) {
        launch();
    }
}
